package com.gym.gymmanagementsys.member;

import com.gym.gymmanagementsys.branch.BranchRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@Controller
@RequestMapping("/members")
public class MemberController {
    private final MemberRepository memberRepo;
    private final BranchRepository branchRepo;

    public MemberController(MemberRepository memberRepo, BranchRepository branchRepo) {
        this.memberRepo = memberRepo;
        this.branchRepo = branchRepo;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("members", memberRepo.findAll());
        model.addAttribute("branches", branchRepo.findAll());
        return "members/list";
    }

    @PostMapping
    public String add(@ModelAttribute Member member, @RequestParam Long branchId) {
        member.setBranch(branchRepo.findById(branchId).orElseThrow());
        member.setJoinDate(LocalDate.now());
        member.setStatus("ACTIVE");
        memberRepo.save(member);
        return "redirect:/members";
    }

    // Deactivate instead of delete, so subscriptions and payments keep their member
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        Member m = memberRepo.findById(id).orElseThrow();
        m.setStatus("INACTIVE");
        memberRepo.save(m);
        return "redirect:/members";
    }

    //if i want to Reactivate someone <-------------------------------------
    @PostMapping("/{id}/reactivate")
    public String reactivate(@PathVariable Long id) {
        Member m = memberRepo.findById(id).orElseThrow();
        m.setStatus("ACTIVE");
        memberRepo.save(m);
        return "redirect:/members";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("member", memberRepo.findById(id).orElseThrow());
        model.addAttribute("branches", branchRepo.findAll());
        return "members/edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute Member form,
                         @RequestParam Long branchId) {
        Member m = memberRepo.findById(id).orElseThrow();
        m.setFirstName(form.getFirstName());
        m.setLastName(form.getLastName());
        m.setSex(form.getSex());
        m.setPhone(form.getPhone());
        m.setEmail(form.getEmail());
        m.setStatus(form.getStatus());
        m.setBranch(branchRepo.findById(branchId).orElseThrow());
        memberRepo.save(m);
        return "redirect:/members";
    }
}