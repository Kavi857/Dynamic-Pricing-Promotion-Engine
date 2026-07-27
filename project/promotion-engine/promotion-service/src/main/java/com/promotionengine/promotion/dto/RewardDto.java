package com.promotionengine.promotion.dto;

public class RewardDto {
    private Long id;
    private String rewardType;
    private Double value;
    private Double maxDiscount;

    public RewardDto() {}
    public RewardDto(String rewardType, Double value, Double maxDiscount) {
        this.rewardType = rewardType;
        this.value = value;
        this.maxDiscount = maxDiscount;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRewardType() { return rewardType; }
    public void setRewardType(String rewardType) { this.rewardType = rewardType; }
    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }
    public Double getMaxDiscount() { return maxDiscount; }
    public void setMaxDiscount(Double maxDiscount) { this.maxDiscount = maxDiscount; }
}
