package com.gym.gymmanagementsys.subscription;

import com.gym.gymmanagementsys.discount.Discount;
import com.gym.gymmanagementsys.discount.DiscountRepository;
import com.gym.gymmanagementsys.member.Member;
import com.gym.gymmanagementsys.member.MemberRepository;
import com.gym.gymmanagementsys.payment.Payment;
import com.gym.gymmanagementsys.payment.PaymentRepository;
import com.gym.gymmanagementsys.plan.MembershipPlan;
import com.gym.gymmanagementsys.plan.MembershipPlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;

@Service
public class SubscriptionService {
    private final MemberRepository memberRepo;
    private final MembershipPlanRepository planRepo;
    private final DiscountRepository discountRepo;
    private final SubscriptionRepository subRepo;
    private final PaymentRepository paymentRepo;

    public SubscriptionService(MemberRepository memberRepo, MembershipPlanRepository planRepo,
                               DiscountRepository discountRepo, SubscriptionRepository subRepo,
                               PaymentRepository paymentRepo) {
        this.memberRepo = memberRepo;
        this.planRepo = planRepo;
        this.discountRepo = discountRepo;
        this.subRepo = subRepo;
        this.paymentRepo = paymentRepo;
    }

    // New subscription for a member who has no active one
    @Transactional
    public Subscription subscribe(Long memberId, Long planId, int months, String method) {
        Member member = memberRepo.findById(memberId).orElseThrow();
        MembershipPlan plan = planRepo.findById(planId).orElseThrow();

        if (subRepo.existsByMemberIdAndStatusAndEndDateGreaterThanEqual(memberId, "ACTIVE", LocalDate.now()))
            throw new IllegalArgumentException(
                    "This member already has an active subscription. Use Change Plan instead.");

        return save(member, plan, months, method, quote(plan, months, BigDecimal.ZERO));
    }

    // Shows what a plan change would cost, without saving anything
    @Transactional(readOnly = true)
    public Quote previewChange(Long subscriptionId, Long newPlanId, int months) {
        Subscription old = subRepo.findById(subscriptionId).orElseThrow();
        MembershipPlan newPlan = planRepo.findById(newPlanId).orElseThrow();
        checkChangeable(old, newPlan);
        return quote(newPlan, months, creditFor(old, LocalDate.now()));
    }

    // Switch an active subscription to another plan, with credit for the unused time
    @Transactional
    public Subscription changePlan(Long subscriptionId, Long newPlanId, int months, String method) {
        Subscription old = subRepo.findById(subscriptionId).orElseThrow();
        MembershipPlan newPlan = planRepo.findById(newPlanId).orElseThrow();
        checkChangeable(old, newPlan);

        LocalDate today = LocalDate.now();
        Quote q = quote(newPlan, months, creditFor(old, today));   // before the old one is closed

        // keep the old record for history
        old.setStatus("CHANGED");
        old.setEndDate(today);
        subRepo.save(old);

        return save(old.getMember(), newPlan, months, method, q);
    }

    private void checkChangeable(Subscription old, MembershipPlan newPlan) {
        if (!"ACTIVE".equals(old.getStatus()) || old.getEndDate().isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Only an active subscription can be changed.");
        if (newPlan.getId().equals(old.getPlan().getId()))
            throw new IllegalArgumentException("The member is already on this plan.");
    }

    // credit = what they paid x (days left / total days)
    private BigDecimal creditFor(Subscription old, LocalDate today) {
        long totalDays = ChronoUnit.DAYS.between(old.getStartDate(), old.getEndDate());
        long daysLeft = ChronoUnit.DAYS.between(today, old.getEndDate());
        if (totalDays <= 0 || daysLeft <= 0) return BigDecimal.ZERO;
        return old.getTotalAmount()
                .multiply(BigDecimal.valueOf(daysLeft))
                .divide(BigDecimal.valueOf(totalDays), 2, RoundingMode.HALF_UP);
    }

    private Quote quote(MembershipPlan plan, int months, BigDecimal credit) {
        if (months < 1) throw new IllegalArgumentException("Months must be at least 1.");

        LocalDate today = LocalDate.now();
        BigDecimal base = plan.getMonthlyPrice().multiply(BigDecimal.valueOf(months));

        // best single applicable discount (no stacking)
        Discount best = discountRepo.findAll().stream()
                .filter(d -> d.isApplicable(today))
                .max(Comparator.comparing(Discount::getPercent))
                .orElse(null);

        BigDecimal off = BigDecimal.ZERO;
        if (best != null) {
            off = base.multiply(best.getPercent())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        // credit can never push the total below zero
        BigDecimal afterDiscount = base.subtract(off);
        BigDecimal usedCredit = credit.min(afterDiscount);
        return new Quote(plan, base, best, off, usedCredit, afterDiscount.subtract(usedCredit));
    }

    private Subscription save(Member member, MembershipPlan plan, int months,
                              String method, Quote q) {
        LocalDate today = LocalDate.now();

        Subscription sub = new Subscription();
        sub.setMember(member);
        sub.setPlan(plan);
        sub.setMonths(months);
        sub.setStartDate(today);
        sub.setEndDate(today.plusMonths(months));
        sub.setStatus("ACTIVE");
        sub.setBaseAmount(q.getBase());
        sub.setDiscountAmount(q.getDiscountAmount());
        sub.setCreditApplied(q.getCredit());
        sub.setTotalAmount(q.getTotal());

        if (q.getDiscount() != null) {
            SubscriptionDiscount sd = new SubscriptionDiscount();
            sd.setSubscription(sub);
            sd.setDiscount(q.getDiscount());
            sd.setAmountOff(q.getDiscountAmount());
            sub.getDiscounts().add(sd);
        }
        subRepo.save(sub);

        Payment p = new Payment();
        p.setSubscription(sub);
        p.setAmount(q.getTotal());
        p.setMethod(method);
        p.setStatus("PAID");
        p.setPaidAt(LocalDateTime.now());
        paymentRepo.save(p);

        member.setStatus("ACTIVE");
        memberRepo.save(member);
        return sub;
    }
}