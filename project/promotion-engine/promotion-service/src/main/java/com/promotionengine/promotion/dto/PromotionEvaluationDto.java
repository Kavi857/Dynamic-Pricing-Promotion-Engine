package com.promotionengine.promotion.dto;

public class PromotionEvaluationDto {
    private Long promotionId;
    private String promotionName;
    private String type;
    private int priority;
    private boolean matched;
    private String matchReason;
    private double discountAmount;
    private double cashbackAmount;
    private boolean selected;
    private boolean stackable;

    public PromotionEvaluationDto() {}

    public Long getPromotionId() { return promotionId; }
    public void setPromotionId(Long promotionId) { this.promotionId = promotionId; }
    public String getPromotionName() { return promotionName; }
    public void setPromotionName(String promotionName) { this.promotionName = promotionName; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
    public boolean isMatched() { return matched; }
    public void setMatched(boolean matched) { this.matched = matched; }
    public String getMatchReason() { return matchReason; }
    public void setMatchReason(String matchReason) { this.matchReason = matchReason; }
    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }
    public double getCashbackAmount() { return cashbackAmount; }
    public void setCashbackAmount(double cashbackAmount) { this.cashbackAmount = cashbackAmount; }
    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
    public boolean isStackable() { return stackable; }
    public void setStackable(boolean stackable) { this.stackable = stackable; }
}
