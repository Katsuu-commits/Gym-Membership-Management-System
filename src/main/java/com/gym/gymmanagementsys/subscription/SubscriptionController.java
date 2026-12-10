package com.gym.gymmanagementsys.subscription;

import com.gym.gymmanagementsys.member.MemberRepository;
import com.gym.gymmanagementsys.plan.MembershipPlanRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/subscriptions")
public class SubscriptionController {
    private final SubscriptionRepository subRepo;
    private final MemberRepository memberRepo;
    private final MembershipPlanRepository planRepo;
    private final SubscriptionService service;

    public SubscriptionController(SubscriptionRepository subRepo, MemberRepository memberRepo,
                                  MembershipPlanRepository planRepo, SubscriptionService service) {
        this.subRepo = subRepo;
        this.memberRepo = memberRepo;
        this.planRepo = planRepo;
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("subscriptions", subRepo.findAll());
        model.addAttribute("members", memberRepo.findAll());
        model.addAttribute("plans", planRepo.findAll());
        return "subscriptions/list";
    }

    @PostMapping
    public String subscribe(@RequestParam Long memberId,
                            @RequestParam Long planId,
                            @RequestParam(defaultValue = "1") int months,
                            @RequestParam String method,
                            RedirectAttributes ra) {
        try {
            service.subscribe(memberId, planId, months, method);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/subscriptions";
    }
}