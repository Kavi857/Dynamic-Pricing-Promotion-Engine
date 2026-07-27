package com.promotionengine.promotion.repository;

import com.promotionengine.promotion.model.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    List<Promotion> findByNameContainingIgnoreCase(String name);

    List<Promotion> findByEnabledTrue();

    List<Promotion> findByType(String type);

}