package com.gym.gymmanagementsys.subscription;

import com.gym.gymmanagementsys.member.Member;
import com.gym.gymmanagementsys.member.MemberRepository;
import com.gym.gymmanagementsys.plan.MembershipPlanRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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
        LocalDate today = LocalDate.now();
        List<Subscription> all = subRepo.findAll();

        List<Subscription> current = all.stream()
                .filter(s -> "ACTIVE".equals(s.getStatus()) && !s.getEndDate().isBefore(today))
                .sorted(Comparator.comparing(Subscription::getId).reversed())
                .toList();

        List<Subscription> past = all.stream()
                .filter(s -> !current.contains(s))
                .sorted(Comparator.comparing(Subscription::getId).reversed())
                .toList();

        // only members without an active subscription can get a new one
        Set<Long> activeMemberIds = current.stream()
                .map(s -> s.getMember().getId())
                .collect(Collectors.toSet());
        List<Member> availableMembers = memberRepo.findAll().stream()
                .filter(m -> !activeMemberIds.contains(m.getId()))
                .toList();

        model.addAttribute("current", current);
        model.addAttribute("past", past);
        model.addAttribute("availableMembers", availableMembers);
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

    // Change Plan page: pick a plan, preview the price
    @GetMapping("/{id}/change")
    public String changeForm(@PathVariable Long id,
                             @RequestParam(required = false) Long planId,
                             @RequestParam(defaultValue = "1") int months,
                             Model model, RedirectAttributes ra) {
        Subscription sub = subRepo.findById(id).orElseThrow();

        if (!"ACTIVE".equals(sub.getStatus()) || sub.getEndDate().isBefore(LocalDate.now())) {
            ra.addFlashAttribute("error", "Only an active subscription can be changed.");
            return "redirect:/subscriptions";
        }

        model.addAttribute("sub", sub);
        model.addAttribute("plans", planRepo.findAll().stream()
                .filter(p -> !p.getId().equals(sub.getPlan().getId()))
                .toList());
        model.addAttribute("planId", planId);
        model.addAttribute("months", months);

        if (planId != null) {
            try {
                model.addAttribute("quote", service.previewChange(id, planId, months));
            } catch (IllegalArgumentException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return "subscriptions/change";
    }

    // Confirm the change
    @PostMapping("/{id}/change")
    public String changePlan(@PathVariable Long id,
                             @RequestParam Long planId,
                             @RequestParam(defaultValue = "1") int months,
                             @RequestParam String method,
                             RedirectAttributes ra) {
        try {
            service.changePlan(id, planId, months, method);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/subscriptions";
    }
}