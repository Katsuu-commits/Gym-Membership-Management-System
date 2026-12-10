package com.gym.gymmanagementsys.subscription;

import com.gym.gymmanagementsys.discount.Discount;
import com.gym.gymmanagementsys.plan.MembershipPlan;
import java.math.BigDecimal;

public class Quote {
    private final MembershipPlan plan;
    private final BigDecimal base;
    private final Discount discount;           // null if no promo applies
    private final BigDecimal discountAmount;
    private final BigDecimal credit;
    private final BigDecimal total;

    public Quote(MembershipPlan plan, BigDecimal base, Discount discount,
                 BigDecimal discountAmount, BigDecimal credit, BigDecimal total) {
        this.plan = plan;
        this.base = base;
        this.discount = discount;
        this.discountAmount = discountAmount;
        this.credit = credit;
        this.total = total;
    }

    public MembershipPlan getPlan() { return plan; }
    public BigDecimal getBase() { return base; }
    public Discount getDiscount() { return discount; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public BigDecimal getCredit() { return credit; }
    public BigDecimal getTotal() { return total; }
}