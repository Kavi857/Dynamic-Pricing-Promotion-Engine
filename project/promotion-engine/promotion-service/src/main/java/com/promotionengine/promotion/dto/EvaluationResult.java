package com.promotionengine.promotion.dto;

import java.util.List;

public class EvaluationResult {
    private double cartTotal;
    private double totalDiscount;
    private double cashbackEarned;
    private double deliveryCharges;
    private double finalPayable;
    private double totalSavings;
    private List<PromotionEvaluationDto> evaluatedPromotions;
    private PromotionEvaluationDto selectedPromotion;
    private String selectionReason;

    public EvaluationResult() {}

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
    public double getTotalSavings() { return totalSavings; }
    public void setTotalSavings(double totalSavings) { this.totalSavings = totalSavings; }
    public List<PromotionEvaluationDto> getEvaluatedPromotions() { return evaluatedPromotions; }
    public void setEvaluatedPromotions(List<PromotionEvaluationDto> evaluatedPromotions) { this.evaluatedPromotions = evaluatedPromotions; }
    public PromotionEvaluationDto getSelectedPromotion() { return selectedPromotion; }
    public void setSelectedPromotion(PromotionEvaluationDto selectedPromotion) { this.selectedPromotion = selectedPromotion; }
    public String getSelectionReason() { return selectionReason; }
    public void setSelectionReason(String selectionReason) { this.selectionReason = selectionReason; }
}
