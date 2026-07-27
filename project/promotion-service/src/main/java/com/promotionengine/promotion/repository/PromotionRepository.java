package com.promotionengine.promotion.repository;

import com.promotionengine.promotion.model.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {
    List<Promotion> findByEnabledTrue();
    List<Promotion> findByNameContainingIgnoreCase(String name);
    List<Promotion> findByType(String type);
}
