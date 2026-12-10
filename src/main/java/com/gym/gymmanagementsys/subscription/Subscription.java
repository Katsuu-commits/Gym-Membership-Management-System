package com.gym.gymmanagementsys.subscription;

import com.gym.gymmanagementsys.member.Member;
import com.gym.gymmanagementsys.plan.MembershipPlan;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Subscription {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "member_id")
    private Member member;

    @ManyToOne(optional = false) @JoinColumn(name = "plan_id")
    private MembershipPlan plan;

    private LocalDate startDate;
    private LocalDate endDate;
    private int months;
    private String status;                     // ACTIVE, CHANGED, EXPIRED

    // price snapshot, so later price changes don't rewrite old records
    @Column(precision = 10, scale = 2) private BigDecimal baseAmount;
    @Column(precision = 10, scale = 2) private BigDecimal discountAmount;
    @Column(precision = 10, scale = 2) private BigDecimal creditApplied;   // credit from a previous plan
    @Column(precision = 10, scale = 2) private BigDecimal totalAmount;

    @OneToMany(mappedBy = "subscription", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<SubscriptionDiscount> discounts = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }
    public MembershipPlan getPlan() { return plan; }
    public void setPlan(MembershipPlan plan) { this.plan = plan; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getMonths() { return months; }
    public void setMonths(int months) { this.months = months; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getBaseAmount() { return baseAmount; }
    public void setBaseAmount(BigDecimal baseAmount) { this.baseAmount = baseAmount; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    public BigDecimal getCreditApplied() { return creditApplied == null ? BigDecimal.ZERO : creditApplied; }
    public void setCreditApplied(BigDecimal creditApplied) { this.creditApplied = creditApplied; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public List<SubscriptionDiscount> getDiscounts() { return discounts; }
    public void setDiscounts(List<SubscriptionDiscount> discounts) { this.discounts = discounts; }
}