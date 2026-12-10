package com.gym.gymmanagementsys.subscription;

import com.gym.gymmanagementsys.discount.Discount;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class SubscriptionDiscount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "subscription_id")
    private Subscription subscription;

    @ManyToOne(optional = false) @JoinColumn(name = "discount_id")
    private Discount discount;

    @Column(precision = 10, scale = 2)
    private BigDecimal amountOff;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Subscription getSubscription() { return subscription; }
    public void setSubscription(Subscription subscription) { this.subscription = subscription; }
    public Discount getDiscount() { return discount; }
    public void setDiscount(Discount discount) { this.discount = discount; }
    public BigDecimal getAmountOff() { return amountOff; }
    public void setAmountOff(BigDecimal amountOff) { this.amountOff = amountOff; }
}