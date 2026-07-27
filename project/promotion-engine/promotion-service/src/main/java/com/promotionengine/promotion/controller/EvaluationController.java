package com.promotionengine.promotion.controller;

import com.promotionengine.promotion.dto.EvaluationRequest;
import com.promotionengine.promotion.dto.EvaluationResult;
import com.promotionengine.promotion.engine.PromotionEngine;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promotions")
public class EvaluationController {

    private final PromotionEngine engine;

    public EvaluationController(PromotionEngine engine) {
        this.engine = engine;
    }

    @PostMapping(
            value = "/evaluate",
            consumes = "application/json",
            produces = "application/json"
    )
    public EvaluationResult evaluate(@RequestBody EvaluationRequest request) {
        return engine.evaluate(request);
    }
}