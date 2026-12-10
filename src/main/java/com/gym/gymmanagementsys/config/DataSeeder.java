package com.gym.gymmanagementsys.config;

import com.gym.gymmanagementsys.branch.Branch;
import com.gym.gymmanagementsys.branch.BranchRepository;
import com.gym.gymmanagementsys.branch.Location;
import com.gym.gymmanagementsys.branch.LocationRepository;
import com.gym.gymmanagementsys.discount.Discount;
import com.gym.gymmanagementsys.discount.DiscountRepository;
import com.gym.gymmanagementsys.plan.Benefit;
import com.gym.gymmanagementsys.plan.BenefitRepository;
import com.gym.gymmanagementsys.plan.MembershipPlan;
import com.gym.gymmanagementsys.plan.MembershipPlanRepository;
import com.gym.gymmanagementsys.plan.PlanBenefit;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataSeeder implements CommandLineRunner {
    private final LocationRepository locationRepo;
    private final BranchRepository branchRepo;
    private final MembershipPlanRepository planRepo;
    private final BenefitRepository benefitRepo;
    private final DiscountRepository discountRepo;

    public DataSeeder(LocationRepository locationRepo, BranchRepository branchRepo,
                      MembershipPlanRepository planRepo, BenefitRepository benefitRepo,
                      DiscountRepository discountRepo) {
        this.locationRepo = locationRepo;
        this.branchRepo = branchRepo;
        this.planRepo = planRepo;
        this.benefitRepo = benefitRepo;
        this.discountRepo = discountRepo;
    }

    @Override
    public void run(String... args) {
        if (branchRepo.count() == 0) {
            Location loc = new Location();
            loc.setStreetAddress("Main Street");
            loc.setPostalCode("8000");
            loc.setCity("Davao City");
            locationRepo.save(loc);

            Branch b = new Branch();
            b.setBranchName("Main Branch");
            b.setLocation(loc);
            branchRepo.save(b);
        }

        if (planRepo.count() == 0) seedPlans();
        if (discountRepo.count() == 0) seedDiscounts();
    }

    private void seedPlans() {
        Benefit access   = benefit("Gym floor access");
        Benefit classes  = benefit("Group classes");
        Benefit locker   = benefit("Locker");
        Benefit branches = benefit("Branch access");
        Benefit trainer  = benefit("Personal trainer");
        Benefit guest    = benefit("Guest pass");
        Benefit towel    = benefit("Towel service");

        MembershipPlan regular = plan("Regular", "1200", "Everything you need for your daily workout.");
        MembershipPlan vip     = plan("VIP", "1500", "The full experience with premium perks.");

        link(regular, access, "Open hours");
        link(regular, classes, "Unlimited classes");
        link(regular, locker, "Shared locker");
        link(regular, branches, "Home branch only");

        link(vip, access, "Open hours + priority entry");
        link(vip, classes, "Unlimited + priority booking");
        link(vip, locker, "Personal locker");
        link(vip, branches, "All branches");
        link(vip, trainer, "2 sessions per month");
        link(vip, guest, "2 guest passes per month");
        link(vip, towel, "Free towel service");

        planRepo.save(regular);
        planRepo.save(vip);
    }

    private void seedDiscounts() {
        // name, type, percent, startMonth, startDay, endMonth, endDay
        discount("Halloween Sale", "HOLIDAY", "10", 10, 25, 10, 31);
        discount("Christmas Sale", "HOLIDAY", "15", 12, 15, 12, 25);
        discount("Gym Anniversary Sale", "ANNIVERSARY", "20", 5, 18, 5, 18);
    }

    private Benefit benefit(String name) {
        Benefit b = new Benefit();
        b.setName(name);
        return benefitRepo.save(b);
    }

    private MembershipPlan plan(String name, String price, String desc) {
        MembershipPlan p = new MembershipPlan();
        p.setName(name);
        p.setMonthlyPrice(new BigDecimal(price));
        p.setDescription(desc);
        return p;
    }

    private void link(MembershipPlan plan, Benefit benefit, String detail) {
        PlanBenefit pb = new PlanBenefit();
        pb.setPlan(plan);
        pb.setBenefit(benefit);
        pb.setDetail(detail);
        plan.getPlanBenefits().add(pb);
    }

    private void discount(String name, String type, String percent,
                          Integer sm, Integer sd, Integer em, Integer ed) {
        Discount d = new Discount();
        d.setName(name);
        d.setType(type);
        d.setPercent(new BigDecimal(percent));
        d.setStartMonth(sm);
        d.setStartDay(sd);
        d.setEndMonth(em);
        d.setEndDay(ed);
        discountRepo.save(d);
    }
}