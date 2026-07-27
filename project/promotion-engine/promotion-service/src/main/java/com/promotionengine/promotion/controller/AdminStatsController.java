package com.promotionengine.promotion.controller;

import com.promotionengine.promotion.service.PromotionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    private final PromotionService promotionService;
    private final Logger log = LoggerFactory.getLogger(AdminStatsController.class);

    public AdminStatsController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @GetMapping
    public Map<String, Long> getStats() {
        log.info("/api/admin/stats requested");
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalPromotions", promotionService.countAll());
        stats.put("activePromotions", promotionService.countActive());
        stats.put("disabledPromotions", promotionService.countDisabled());
        stats.put("seasonalPromotions", promotionService.countByType("SEASONAL"));
        stats.put("couponPromotions", promotionService.countByType("COUPON"));
        stats.put("autoApplyPromotions", promotionService.countByType("AUTO"));
        return stats;
    }
}
