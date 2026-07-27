package com.promotionengine.product.service;

import com.promotionengine.product.dto.CategoryDto;
import com.promotionengine.product.dto.ProductDto;
import com.promotionengine.product.model.Category;
import com.promotionengine.product.model.Product;
import com.promotionengine.product.repository.CategoryRepository;
import com.promotionengine.product.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryDto(c.getId(), c.getName(), c.getDescription()))
                .collect(Collectors.toList());
    }

    public List<ProductDto> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<ProductDto> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<ProductDto> getProductById(Long id) {
        return productRepository.findById(id).map(this::toDto);
    }

    public Optional<ProductDto> getProductByName(String name) {
        return productRepository.findByName(name).map(this::toDto);
    }

    private ProductDto toDto(Product p) {
        return new ProductDto(
                p.getId(), p.getName(), p.getDescription(), p.getPrice(),
                p.getImageUrl(), p.getCategory().getId(), p.getCategory().getName());
    }

    public Category saveCategory(Category category) {
        return categoryRepository.save(category);
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public Optional<Category> findCategoryByName(String name) {
        return categoryRepository.findByName(name);
    }
}
