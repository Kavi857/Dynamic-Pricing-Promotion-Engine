package com.promotionengine.promotion.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PromotionDto {
    private Long id;
    private String name;
    private String description;
    private String type;
    private int priority;
    private boolean enabled;
    private LocalDate validFrom;
    private LocalDate validUntil;
    private boolean autoApply;
    private boolean stackable;
    private String couponCode;
    private int usageLimit;
    private int usedCount;
    private List<ConditionDto> conditions = new ArrayList<>();
    private List<RewardDto> rewards = new ArrayList<>();

    public PromotionDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public LocalDate getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }
    public LocalDate getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDate validUntil) { this.validUntil = validUntil; }
    public boolean isAutoApply() { return autoApply; }
    public void setAutoApply(boolean autoApply) { this.autoApply = autoApply; }
    public boolean isStackable() { return stackable; }
    public void setStackable(boolean stackable) { this.stackable = stackable; }
    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
    public int getUsageLimit() { return usageLimit; }
    public void setUsageLimit(int usageLimit) { this.usageLimit = usageLimit; }
    public int getUsedCount() { return usedCount; }
    public void setUsedCount(int usedCount) { this.usedCount = usedCount; }
    public List<ConditionDto> getConditions() { return conditions; }
    public void setConditions(List<ConditionDto> conditions) { this.conditions = conditions; }
    public List<RewardDto> getRewards() { return rewards; }
    public void setRewards(List<RewardDto> rewards) { this.rewards = rewards; }
}
