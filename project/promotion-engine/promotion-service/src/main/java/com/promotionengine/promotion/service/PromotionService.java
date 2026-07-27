package com.promotionengine.promotion.service;

import com.promotionengine.promotion.dto.PromotionDto;
import com.promotionengine.promotion.model.Promotion;
import com.promotionengine.promotion.model.PromotionCondition;
import com.promotionengine.promotion.model.PromotionReward;
import com.promotionengine.promotion.repository.PromotionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PromotionService {

    private final PromotionRepository promotionRepository;

    public PromotionService(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    public List<PromotionDto> getAllPromotions() {
        return promotionRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public PromotionDto getPromotionById(Long id) {
        return promotionRepository.findById(id).map(this::toDto).orElse(null);
    }

    public List<PromotionDto> searchPromotions(String name) {
        return promotionRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public PromotionDto createPromotion(PromotionDto dto) {
        // Normalize coupon code to uppercase for consistency
        if (dto.getCouponCode() != null && !dto.getCouponCode().isBlank()) {
            dto.setCouponCode(dto.getCouponCode().trim().toUpperCase());
        }
        Promotion p = toEntity(dto);
        return toDto(promotionRepository.save(p));
    }

    public PromotionDto updatePromotion(Long id, PromotionDto dto) {
        // Normalize coupon code to uppercase for consistency
        if (dto.getCouponCode() != null && !dto.getCouponCode().isBlank()) {
            dto.setCouponCode(dto.getCouponCode().trim().toUpperCase());
        }
        Promotion existing = promotionRepository.findById(id).orElseThrow();
        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setType(dto.getType());
        existing.setPriority(dto.getPriority());
        existing.setEnabled(dto.isEnabled());
        existing.setValidFrom(dto.getValidFrom());
        existing.setValidUntil(dto.getValidUntil());
        existing.setAutoApply(dto.isAutoApply());
        existing.setStackable(dto.isStackable());
        existing.setCouponCode(dto.getCouponCode());
        existing.setUsageLimit(dto.getUsageLimit());

        existing.getConditions().clear();
        if (dto.getConditions() != null) {
            for (var cd : dto.getConditions()) {
                PromotionCondition c = new PromotionCondition();
                c.setField(cd.getField());
                c.setOperator(cd.getOperator());
                c.setValue(cd.getValue());
                c.setPromotion(existing);
                existing.getConditions().add(c);
            }
        }

        existing.getRewards().clear();
        if (dto.getRewards() != null) {
            for (var rd : dto.getRewards()) {
                PromotionReward r = new PromotionReward();
                r.setRewardType(rd.getRewardType());
                r.setValue(rd.getValue());
                r.setMaxDiscount(rd.getMaxDiscount());
                r.setPromotion(existing);
                existing.getRewards().add(r);
            }
        }

        return toDto(promotionRepository.save(existing));
    }

    public void deletePromotion(Long id) {
        promotionRepository.deleteById(id);
    }

    public PromotionDto toggleEnabled(Long id, boolean enabled) {
        Promotion p = promotionRepository.findById(id).orElseThrow();
        p.setEnabled(enabled);
        return toDto(promotionRepository.save(p));
    }

    public long countAll() { return promotionRepository.count(); }
    public long countActive() { return promotionRepository.findByEnabledTrue().size(); }
    public long countDisabled() { return countAll() - countActive(); }
    public long countByType(String type) { return promotionRepository.findByType(type).size(); }

    private PromotionDto toDto(Promotion p) {
        PromotionDto dto = new PromotionDto();
        dto.setId(p.getId());
        dto.setName(p.getName());
        dto.setDescription(p.getDescription());
        dto.setType(p.getType());
        dto.setPriority(p.getPriority());
        dto.setEnabled(p.isEnabled());
        dto.setValidFrom(p.getValidFrom());
        dto.setValidUntil(p.getValidUntil());
        dto.setAutoApply(p.isAutoApply());
        dto.setStackable(p.isStackable());
        dto.setCouponCode(p.getCouponCode());
        dto.setUsageLimit(p.getUsageLimit());
        dto.setUsedCount(p.getUsedCount());
        dto.setConditions(p.getConditions().stream().map(c -> {
            var cd = new com.promotionengine.promotion.dto.ConditionDto();
            cd.setId(c.getId());
            cd.setField(c.getField());
            cd.setOperator(c.getOperator());
            cd.setValue(c.getValue());
            return cd;
        }).collect(Collectors.toList()));
        dto.setRewards(p.getRewards().stream().map(r -> {
            var rd = new com.promotionengine.promotion.dto.RewardDto();
            rd.setId(r.getId());
            rd.setRewardType(r.getRewardType());
            rd.setValue(r.getValue());
            rd.setMaxDiscount(r.getMaxDiscount());
            return rd;
        }).collect(Collectors.toList()));
        return dto;
    }

    private Promotion toEntity(PromotionDto dto) {
        Promotion p = new Promotion();
        p.setName(dto.getName());
        p.setDescription(dto.getDescription());
        p.setType(dto.getType());
        p.setPriority(dto.getPriority());
        p.setEnabled(dto.isEnabled());
        p.setValidFrom(dto.getValidFrom());
        p.setValidUntil(dto.getValidUntil());
        p.setAutoApply(dto.isAutoApply());
        p.setStackable(dto.isStackable());
        p.setCouponCode(dto.getCouponCode());
        p.setUsageLimit(dto.getUsageLimit());
        p.setUsedCount(0);

        if (dto.getConditions() != null) {
            for (var cd : dto.getConditions()) {
                PromotionCondition c = new PromotionCondition();
                c.setField(cd.getField());
                c.setOperator(cd.getOperator());
                c.setValue(cd.getValue());
                c.setPromotion(p);
                p.getConditions().add(c);
            }
        }
        if (dto.getRewards() != null) {
            for (var rd : dto.getRewards()) {
                PromotionReward r = new PromotionReward();
                r.setRewardType(rd.getRewardType());
                r.setValue(rd.getValue());
                r.setMaxDiscount(rd.getMaxDiscount());
                r.setPromotion(p);
                p.getRewards().add(r);
            }
        }
        return p;
    }
}
