package com.promotionengine.order.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "product-service")
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    Map<String, Object> getProductById(@PathVariable Long id);

    @GetMapping("/api/products")
    Object getAllProducts();

    @GetMapping("/api/categories")
    Object getAllCategories();
}
