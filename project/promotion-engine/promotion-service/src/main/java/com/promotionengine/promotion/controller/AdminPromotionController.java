package com.promotionengine.promotion.controller;

import com.promotionengine.promotion.dto.PromotionDto;
import com.promotionengine.promotion.service.PromotionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/promotions")
public class AdminPromotionController {

    private final PromotionService promotionService;
    private final Logger log = LoggerFactory.getLogger(AdminPromotionController.class);

    public AdminPromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @GetMapping
    public List<PromotionDto> getAll(@RequestParam(required = false) String search) {
        log.info("/api/admin/promotions GET requested, search={}", search);
        if (search != null && !search.isBlank()) {
            return promotionService.searchPromotions(search);
        }
        return promotionService.getAllPromotions();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PromotionDto> getById(@PathVariable Long id) {
        PromotionDto dto = promotionService.getPromotionById(id);
        return dto != null ? ResponseEntity.ok(dto) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public PromotionDto create(@RequestBody PromotionDto dto) {
        try {
            log.info("/api/admin/promotions POST requested - creating promotion: {}", dto.getName());
            PromotionDto created = promotionService.createPromotion(dto);
            log.info("Promotion created successfully with ID: {}", created.getId());
            return created;
        } catch (Exception e) {
            log.error("Error creating promotion", e);
            throw e;
        }
    }

    @PutMapping("/{id}")
    public PromotionDto update(@PathVariable Long id, @RequestBody PromotionDto dto) {
        try {
            log.info("/api/admin/promotions/{} PUT requested - updating promotion", id);
            PromotionDto updated = promotionService.updatePromotion(id, dto);
            log.info("Promotion {} updated successfully", id);
            return updated;
        } catch (Exception e) {
            log.error("Error updating promotion {}", id, e);
            throw e;
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        promotionService.deletePromotion(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/toggle")
    public PromotionDto toggle(@PathVariable Long id, @RequestParam boolean enabled) {
        return promotionService.toggleEnabled(id, enabled);
    }
}
