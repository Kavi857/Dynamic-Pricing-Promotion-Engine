package com.promotionengine.promotion.config;

import com.promotionengine.promotion.model.Promotion;
import com.promotionengine.promotion.model.PromotionCondition;
import com.promotionengine.promotion.model.PromotionReward;
import com.promotionengine.promotion.repository.PromotionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class PromotionSeeder {

    @Bean
    CommandLineRunner seedPromotions(PromotionRepository repo) {
        return args -> {
            if (repo.count() > 0) return;

            Promotion p1 = new Promotion();
            p1.setName("10% off on orders above $50");
            p1.setDescription("Percentage discount for medium carts");
            p1.setType("AUTO");
            p1.setPriority(2);
            p1.setEnabled(true);
            p1.setValidFrom(LocalDate.now().minusDays(10));
            p1.setValidUntil(LocalDate.now().plusDays(30));
            p1.setAutoApply(true);
            p1.setStackable(false);
            p1.setUsageLimit(0);

            PromotionCondition c1 = new PromotionCondition();
            c1.setField("cartTotal");
            c1.setOperator(">");
            c1.setValue("50");
            c1.setPromotion(p1);
            p1.getConditions().add(c1);

            PromotionReward r1 = new PromotionReward();
            r1.setRewardType("PERCENTAGE_DISCOUNT");
            r1.setValue(10.0);
            r1.setMaxDiscount(20.0);
            r1.setPromotion(p1);
            p1.getRewards().add(r1);
            repo.save(p1);

            Promotion p2 = new Promotion();
            p2.setName("Flat $15 off Electronics");
            p2.setDescription("Flat discount when buying electronics");
            p2.setType("AUTO");
            p2.setPriority(3);
            p2.setEnabled(true);
            p2.setValidFrom(LocalDate.now().minusDays(5));
            p2.setValidUntil(LocalDate.now().plusDays(60));
            p2.setAutoApply(true);
            p2.setStackable(false);

            PromotionCondition c2 = new PromotionCondition();
            c2.setField("category");
            c2.setOperator("contains");
            c2.setValue("Electronics");
            c2.setPromotion(p2);
            p2.getConditions().add(c2);

            PromotionReward r2 = new PromotionReward();
            r2.setRewardType("FLAT_DISCOUNT");
            r2.setValue(15.0);
            r2.setPromotion(p2);
            p2.getRewards().add(r2);
            repo.save(p2);

            Promotion p3 = new Promotion();
            p3.setName("SAVE20 - $20 off over $100");
            p3.setDescription("Coupon based discount");
            p3.setType("COUPON");
            p3.setPriority(5);
            p3.setEnabled(true);
            p3.setValidFrom(LocalDate.now().minusDays(1));
            p3.setValidUntil(LocalDate.now().plusDays(90));
            p3.setAutoApply(false);
            p3.setStackable(false);
            p3.setCouponCode("SAVE20");
            p3.setUsageLimit(100);

            PromotionCondition c3a = new PromotionCondition();
            c3a.setField("cartTotal");
            c3a.setOperator(">");
            c3a.setValue("100");
            c3a.setPromotion(p3);
            p3.getConditions().add(c3a);

            PromotionReward r3 = new PromotionReward();
            r3.setRewardType("FLAT_DISCOUNT");
            r3.setValue(20.0);
            r3.setPromotion(p3);
            p3.getRewards().add(r3);
            repo.save(p3);

            Promotion p4 = new Promotion();
            p4.setName("5% Cashback on Food");
            p4.setDescription("Stackable cashback on food items");
            p4.setType("AUTO");
            p4.setPriority(1);
            p4.setEnabled(true);
            p4.setValidFrom(LocalDate.now().minusDays(20));
            p4.setValidUntil(LocalDate.now().plusDays(120));
            p4.setAutoApply(true);
            p4.setStackable(true);

            PromotionCondition c4 = new PromotionCondition();
            c4.setField("category");
            c4.setOperator("contains");
            c4.setValue("Food");
            c4.setPromotion(p4);
            p4.getConditions().add(c4);

            PromotionReward r4 = new PromotionReward();
            r4.setRewardType("CASHBACK");
            r4.setValue(5.0);
            r4.setPromotion(p4);
            p4.getRewards().add(r4);
            repo.save(p4);

            Promotion p5 = new Promotion();
            p5.setName("Holiday Season 25% off");
            p5.setDescription("Seasonal promotion");
            p5.setType("SEASONAL");
            p5.setPriority(4);
            p5.setEnabled(true);
            p5.setValidFrom(LocalDate.now().minusDays(30));
            p5.setValidUntil(LocalDate.now().plusDays(365));
            p5.setAutoApply(true);
            p5.setStackable(false);

            PromotionCondition c5 = new PromotionCondition();
            c5.setField("cartTotal");
            c5.setOperator(">");
            c5.setValue("200");
            c5.setPromotion(p5);
            p5.getConditions().add(c5);

            PromotionReward r5 = new PromotionReward();
            r5.setRewardType("PERCENTAGE_DISCOUNT");
            r5.setValue(25.0);
            r5.setMaxDiscount(100.0);
            r5.setPromotion(p5);
            p5.getRewards().add(r5);
            repo.save(p5);
        };
    }
}
