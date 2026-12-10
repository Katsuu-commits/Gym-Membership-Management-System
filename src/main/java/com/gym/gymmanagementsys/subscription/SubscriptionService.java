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

    @Transactional
    public Subscription subscribe(Long memberId, Long planId, int months, String method) {
        if (months < 1) throw new IllegalArgumentException("Months must be at least 1.");

        Member member = memberRepo.findById(memberId).orElseThrow();
        MembershipPlan plan = planRepo.findById(planId).orElseThrow();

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

        Subscription sub = new Subscription();
        sub.setMember(member);
        sub.setPlan(plan);
        sub.setMonths(months);
        sub.setStartDate(today);
        sub.setEndDate(today.plusMonths(months));
        sub.setStatus("ACTIVE");
        sub.setBaseAmount(base);
        sub.setDiscountAmount(off);
        sub.setTotalAmount(base.subtract(off));

        if (best != null) {
            SubscriptionDiscount sd = new SubscriptionDiscount();
            sd.setSubscription(sub);
            sd.setDiscount(best);
            sd.setAmountOff(off);
            sub.getDiscounts().add(sd);
        }
        subRepo.save(sub);

        Payment p = new Payment();
        p.setSubscription(sub);
        p.setAmount(sub.getTotalAmount());
        p.setMethod(method);
        p.setStatus("PAID");
        p.setPaidAt(LocalDateTime.now());
        paymentRepo.save(p);

        member.setStatus("ACTIVE");
        memberRepo.save(member);
        return sub;
    }
}