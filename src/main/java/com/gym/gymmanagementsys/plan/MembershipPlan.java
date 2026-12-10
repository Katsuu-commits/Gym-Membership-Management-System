package com.gym.gymmanagementsys.plan;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
public class MembershipPlan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;                       // Student, Regular, VIP
    private String description;
    @Column(precision = 10, scale = 2)
    private BigDecimal monthlyPrice;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PlanBenefit> planBenefits = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getMonthlyPrice() { return monthlyPrice; }
    public void setMonthlyPrice(BigDecimal monthlyPrice) { this.monthlyPrice = monthlyPrice; }
    public List<PlanBenefit> getPlanBenefits() { return planBenefits; }
    public void setPlanBenefits(List<PlanBenefit> planBenefits) { this.planBenefits = planBenefits; }
}
