package com.promotionengine.promotion.repository;

import com.promotionengine.promotion.model.PromotionReward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PromotionRewardRepository extends JpaRepository<PromotionReward, Long> {
    List<PromotionReward> findByPromotionId(Long promotionId);
}

