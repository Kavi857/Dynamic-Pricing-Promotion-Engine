package com.promotionengine.order.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double cartTotal;
    private double totalDiscount;
    private double cashbackEarned;
    private double deliveryCharges;
    private double finalPayable;
    private String selectedPromotionName;
    private String selectionReason;
    private LocalDateTime createdAt;

    public Order() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public double getCartTotal() { return cartTotal; }
    public void setCartTotal(double cartTotal) { this.cartTotal = cartTotal; }
    public double getTotalDiscount() { return totalDiscount; }
    public void setTotalDiscount(double totalDiscount) { this.totalDiscount = totalDiscount; }
    public double getCashbackEarned() { return cashbackEarned; }
    public void setCashbackEarned(double cashbackEarned) { this.cashbackEarned = cashbackEarned; }
    public double getDeliveryCharges() { return deliveryCharges; }
    public void setDeliveryCharges(double deliveryCharges) { this.deliveryCharges = deliveryCharges; }
    public double getFinalPayable() { return finalPayable; }
    public void setFinalPayable(double finalPayable) { this.finalPayable = finalPayable; }
    public String getSelectedPromotionName() { return selectedPromotionName; }
    public void setSelectedPromotionName(String selectedPromotionName) { this.selectedPromotionName = selectedPromotionName; }
    public String getSelectionReason() { return selectionReason; }
    public void setSelectionReason(String selectionReason) { this.selectionReason = selectionReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
