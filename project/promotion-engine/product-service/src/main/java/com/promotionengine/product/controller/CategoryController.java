package com.promotionengine.product.controller;

import com.promotionengine.product.dto.CategoryDto;
import com.promotionengine.product.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final ProductService productService;

    public CategoryController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<CategoryDto> getAllCategories() {
        return productService.getAllCategories();
    }
}
