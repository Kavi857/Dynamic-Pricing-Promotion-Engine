package com.promotionengine.promotion.engine;

import com.promotionengine.promotion.dto.EvaluationRequest;
import com.promotionengine.promotion.dto.EvaluationResult;
import com.promotionengine.promotion.dto.PromotionEvaluationDto;
import com.promotionengine.promotion.model.Promotion;
import com.promotionengine.promotion.model.PromotionReward;
import com.promotionengine.promotion.repository.PromotionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PromotionEngine {

    private final PromotionRepository promotionRepository;
    private final Logger log = LoggerFactory.getLogger(PromotionEngine.class);

    public PromotionEngine(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    public EvaluationResult evaluate(EvaluationRequest request) {
        EvaluationContext ctx = new EvaluationContext(request.getItems(), request.getCouponCodes());
        List<Promotion> active = promotionRepository.findByEnabledTrue();

        List<PromotionEvaluationDto> evaluated = new ArrayList<>();
        for (Promotion p : active) {
            evaluated.add(evaluatePromotion(p, ctx, request));
        }

        List<PromotionEvaluationDto> matched = evaluated.stream()
                .filter(PromotionEvaluationDto::isMatched)
                .collect(Collectors.toList());

        EvaluationResult result = new EvaluationResult();
        result.setCartTotal(ctx.getCartTotal());
        result.setEvaluatedPromotions(evaluated);

        double totalDiscount = 0;
        double totalCashback = 0;
        List<PromotionEvaluationDto> selected = new ArrayList<>();

        List<PromotionEvaluationDto> stackables = matched.stream()
                .filter(PromotionEvaluationDto::isStackable)
                .collect(Collectors.toList());
        PromotionEvaluationDto best = matched.stream()
                .filter(e -> !e.isStackable())
                .max(Comparator.comparingDouble(PromotionEvaluationDto::getDiscountAmount))
                .orElse(null);

        if (best != null) {
            best.setSelected(true);
            selected.add(best);
            totalDiscount += best.getDiscountAmount();
            totalCashback += best.getCashbackAmount();
        }
        for (PromotionEvaluationDto s : stackables) {
            if (s.isSelected()) continue;
            s.setSelected(true);
            selected.add(s);
            totalDiscount += s.getDiscountAmount();
            totalCashback += s.getCashbackAmount();
        }

        if (totalDiscount > ctx.getCartTotal()) totalDiscount = ctx.getCartTotal();

        double delivery = request.getDeliveryCharges();
        double finalPayable = ctx.getCartTotal() - totalDiscount + delivery;
        double savings = totalDiscount;

        result.setTotalDiscount(round(totalDiscount));
        result.setCashbackEarned(round(totalCashback));
        result.setDeliveryCharges(round(delivery));
        result.setFinalPayable(round(finalPayable));
        result.setTotalSavings(round(savings));

        if (best != null) {
            result.setSelectedPromotion(best);
            result.setSelectionReason("Highest discount non-stackable promotion selected: " + best.getPromotionName()
                    + " (priority " + best.getPriority() + ", discount " + best.getDiscountAmount() + ")");
        } else if (!stackables.isEmpty()) {
            result.setSelectedPromotion(stackables.get(0));
            result.setSelectionReason("Stackable promotions applied together: "
                    + stackables.stream().map(PromotionEvaluationDto::getPromotionName).reduce((a, b) -> a + " + " + b).orElse(""));
        } else {
            result.setSelectionReason("No promotion matched the cart.");
        }

        return result;
    }

    private PromotionEvaluationDto evaluatePromotion(Promotion p, EvaluationContext ctx, EvaluationRequest req) {
        PromotionEvaluationDto dto = new PromotionEvaluationDto();
        dto.setPromotionId(p.getId());
        dto.setPromotionName(p.getName());
        dto.setType(p.getType());
        dto.setPriority(p.getPriority());
        dto.setStackable(p.isStackable());
        log.info("Evaluating promotion: {} (type={}, priority={})", p.getName(), p.getType(), p.getPriority());

        if (!isWithinValidity(p)) {
            dto.setMatched(false);
            dto.setMatchReason("Promotion not within valid date range (" + p.getValidFrom() + " to " + p.getValidUntil() + ")");
            log.info("  -> Not matched: outside validity period");
            return dto;
        }
        if (p.getUsageLimit() > 0 && p.getUsedCount() >= p.getUsageLimit()) {
            dto.setMatched(false);
            dto.setMatchReason("Promotion usage limit reached (" + p.getUsageLimit() + ")");
            log.info("  -> Not matched: usage limit reached");
            return dto;
        }
        if ("COUPON".equalsIgnoreCase(p.getType()) && p.getCouponCode() != null && !p.getCouponCode().isBlank()) {
            // Case-insensitive coupon code matching
            String promotionCode = p.getCouponCode().trim().toUpperCase();
            boolean codeFound = ctx.getCouponCodes().stream()
                    .anyMatch(code -> code.trim().toUpperCase().equals(promotionCode));
            log.info("Checking COUPON promotion '{}' - code='{}', provided codes={}, match={}", 
                p.getName(), promotionCode, ctx.getCouponCodes(), codeFound);
            if (!codeFound) {
                dto.setMatched(false);
                dto.setMatchReason("Required coupon code not provided: " + promotionCode + ". Provided codes: " + ctx.getCouponCodes());
                log.info("  -> Not matched: coupon code mismatch");
                return dto;
            }
        }

        boolean conditionsMet = ConditionEvaluator.evaluate(p.getConditions(), ctx);
        if (!conditionsMet) {
            dto.setMatched(false);
            dto.setMatchReason("One or more conditions did not match the cart.");
            log.info("  -> Not matched: conditions not met");
            return dto;
        }

        dto.setMatched(true);
        dto.setMatchReason("All conditions matched the cart.");
        applyRewards(p, ctx, req, dto);
        log.info("  -> MATCHED! Discount=${}, Cashback=${}", dto.getDiscountAmount(), dto.getCashbackAmount());
        return dto;
    }

    private void applyRewards(Promotion p, EvaluationContext ctx, EvaluationRequest req, PromotionEvaluationDto dto) {
        double discount = 0;
        double cashback = 0;
        for (PromotionReward r : p.getRewards()) {
            switch (r.getRewardType().toUpperCase()) {
                case "PERCENTAGE_DISCOUNT" -> {
                    double d = ctx.getCartTotal() * (r.getValue() / 100.0);
                    if (r.getMaxDiscount() != null && r.getMaxDiscount() > 0 && d > r.getMaxDiscount()) {
                        d = r.getMaxDiscount();
                    }
                    discount += d;
                }
                case "FLAT_DISCOUNT" -> discount += r.getValue();
                case "CASHBACK" -> cashback += r.getValue();
                case "FREE_DELIVERY" -> discount += req.getDeliveryCharges();
            }
        }
        dto.setDiscountAmount(round(discount));
        dto.setCashbackAmount(round(cashback));
    }

    private boolean isWithinValidity(Promotion p) {
        LocalDate today = LocalDate.now();
        if (p.getValidFrom() != null && today.isBefore(p.getValidFrom())) return false;
        if (p.getValidUntil() != null && today.isAfter(p.getValidUntil())) return false;
        return true;
    }

    private double round(double v) { return Math.round(v * 100.0) / 100.0; }
}
