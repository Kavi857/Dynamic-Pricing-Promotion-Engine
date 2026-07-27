package com.promotionengine.order.feign;

import com.promotionengine.order.dto.EvaluationRequest;
import com.promotionengine.order.dto.EvaluationResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "promotion-service")
public interface PromotionClient {

    @PostMapping("/api/promotions/evaluate")
    EvaluationResult evaluate(@RequestBody EvaluationRequest request);
}
