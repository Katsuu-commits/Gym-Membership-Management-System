package com.gym.gymmanagementsys.plan;

import com.gym.gymmanagementsys.discount.DiscountRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/plans")
public class PlanController {
    private final MembershipPlanRepository planRepo;
    private final DiscountRepository discountRepo;

    public PlanController(MembershipPlanRepository planRepo, DiscountRepository discountRepo) {
        this.planRepo = planRepo;
        this.discountRepo = discountRepo;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("plans", planRepo.findAllWithBenefits());
        model.addAttribute("discounts", discountRepo.findAll());
        return "plans/list";
    }
}
