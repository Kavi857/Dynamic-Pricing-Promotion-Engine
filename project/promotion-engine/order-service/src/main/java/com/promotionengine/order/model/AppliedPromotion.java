package com.promotionengine.order.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "applied_promotions")
public class AppliedPromotion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long promotionId;
    private String promotionName;
    private String type;
    private double discountAmount;
    private double cashbackAmount;
    private boolean selected;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    public AppliedPromotion() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPromotionId() { return promotionId; }
    public void setPromotionId(Long promotionId) { this.promotionId = promotionId; }
    public String getPromotionName() { return promotionName; }
    public void setPromotionName(String promotionName) { this.promotionName = promotionName; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }
    public double getCashbackAmount() { return cashbackAmount; }
    public void setCashbackAmount(double cashbackAmount) { this.cashbackAmount = cashbackAmount; }
    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
}
