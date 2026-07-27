package com.promotionengine.product.config;

import com.promotionengine.product.model.Category;
import com.promotionengine.product.model.Product;
import com.promotionengine.product.repository.CategoryRepository;
import com.promotionengine.product.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedProducts(CategoryRepository categoryRepository, ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() > 0) return;

            // Check if categories exist, if not create them
            Category food = categoryRepository.findByName("Food")
                    .orElseGet(() -> categoryRepository.save(new Category("Food", "Food and beverages")));
            Category electronics = categoryRepository.findByName("Electronics")
                    .orElseGet(() -> categoryRepository.save(new Category("Electronics", "Electronic gadgets and accessories")));
            Category clothing = categoryRepository.findByName("Clothing")
                    .orElseGet(() -> categoryRepository.save(new Category("Clothing", "Apparel and footwear")));

            saveProduct(productRepository, "Pizza", "Cheese pizza", 12.99, "https://images.pexels.com/photos/315755/pexels-photo-315755.jpeg?auto=compress&cs=tinysrgb&w=400", food);
            saveProduct(productRepository, "Burger", "Classic beef burger", 8.49, "https://images.pexels.com/photos/1639557/pexels-photo-1639557.jpeg?auto=compress&cs=tinysrgb&w=400", food);
            saveProduct(productRepository, "Coffee", "Hot brewed coffee", 3.99, "https://images.pexels.com/photos/302899/pexels-photo-302899.jpeg?auto=compress&cs=tinysrgb&w=400", food);
            saveProduct(productRepository, "Pasta", "Italian pasta", 10.99, "https://images.pexels.com/photos/1437267/pexels-photo-1437267.jpeg?auto=compress&cs=tinysrgb&w=400", food);

            saveProduct(productRepository, "Laptop", "15-inch laptop", 899.00, "https://images.pexels.com/photos/18105/pexels-photo.jpg?auto=compress&cs=tinysrgb&w=400", electronics);
            saveProduct(productRepository, "Keyboard", "Mechanical keyboard", 49.99, "https://images.pexels.com/photos/1772123/pexels-photo-1772123.jpeg?auto=compress&cs=tinysrgb&w=400", electronics);
            saveProduct(productRepository, "Mouse", "Wireless mouse", 24.99, "https://images.pexels.com/photos/788946/pexels-photo-788946.jpeg?auto=compress&cs=tinysrgb&w=400", electronics);
            saveProduct(productRepository, "Smart Watch", "Fitness smart watch", 199.00, "https://images.pexels.com/photos/437037/pexels-photo-437037.jpeg?auto=compress&cs=tinysrgb&w=400", electronics);

            saveProduct(productRepository, "Shoes", "Running shoes", 59.99, "https://images.pexels.com/photos/2529148/pexels-photo-2529148.jpeg?auto=compress&cs=tinysrgb&w=400", clothing);
            saveProduct(productRepository, "Jacket", "Winter jacket", 89.99, "https://images.pexels.com/photos/769733/pexels-photo-769733.jpeg?auto=compress&cs=tinysrgb&w=400", clothing);
            saveProduct(productRepository, "T-Shirt", "Cotton t-shirt", 19.99, "https://images.pexels.com/photos/996329/pexels-photo-996329.jpeg?auto=compress&cs=tinysrgb&w=400", clothing);
        };
    }

    private void saveProduct(ProductRepository repo, String name, String desc, double price, String url, Category cat) {
        repo.save(new Product(name, desc, price, url, cat));
    }
}
