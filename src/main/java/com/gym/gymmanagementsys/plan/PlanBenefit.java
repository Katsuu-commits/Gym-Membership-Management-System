package com.gym.gymmanagementsys.plan;

import jakarta.persistence.*;

@Entity
public class PlanBenefit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "plan_id")
    private MembershipPlan plan;

    @ManyToOne(optional = false)
    @JoinColumn(name = "benefit_id")
    private Benefit benefit;

    private String detail;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public MembershipPlan getPlan() { return plan; }
    public void setPlan(MembershipPlan plan) { this.plan = plan; }
    public Benefit getBenefit() { return benefit; }
    public void setBenefit(Benefit benefit) { this.benefit = benefit; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
}
