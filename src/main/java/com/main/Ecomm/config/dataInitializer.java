package com.main.Ecomm.config;

import com.main.Ecomm.model.Product;
import com.main.Ecomm.model.User;
import com.main.Ecomm.repo.ProductRepository;
import com.main.Ecomm.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

public class dataInitializer {
    @Component
    public class DataInitializer implements CommandLineRunner {

        @Autowired
        private ProductRepository productRepository;

        @Autowired
        private UserRepository userRepository;

        // (Optional but Recommended) Inject the password encoder if you implemented security
        // @Autowired
        // private BCryptPasswordEncoder passwordEncoder;

        @Override
        public void run(String... args) throws Exception {

            // Only add data if the database is empty to avoid duplicates on every restart
            if (productRepository.count() == 0 && userRepository.count() == 0) {
                System.out.println("Database is empty. Loading initial data...");

                // Create Products
                Product laptop = new Product();
                laptop.setName("Laptop");
                laptop.setDescription("High-performance laptop for gaming and work");
                laptop.setPrice(75000);
                laptop.setCategory("Electronics");
                laptop.setImageUrl("https://cdn.pixabay.com/photo/2020/10/21/10/07/laptop-5672901_1280.jpg");

                Product macbook = new Product();
                macbook.setName("Apple Macbook");
                macbook.setDescription("Lightweight and powerful Macbook with Retina Display");
                macbook.setPrice(95000);
                macbook.setCategory("Electronics");
                macbook.setImageUrl("https://cdn.pixabay.com/photo/2016/11/29/05/06/apple-1867461_1280.jpg");

                Product menShirt = new Product();
                menShirt.setName("Men Shirts");
                menShirt.setDescription("Cotton casual shirts for men");
                menShirt.setPrice(1999);
                menShirt.setCategory("Clothing");
                menShirt.setImageUrl("https://cdn.pixabay.com/photo/2014/08/26/21/49/shirts-428618_640.jpg");

                productRepository.saveAll(List.of(laptop, macbook, menShirt));

                // Create a User
                User user = new User();
                user.setName("Shivank");
                user.setEmail("shivank@gmail.com");
                // IMPORTANT: If you have security, you MUST hash the password
                // user.setPassword(passwordEncoder.encode("123"));

                // If you don't have security yet:
                user.setPassword("123");

                userRepository.save(user);

                System.out.println("Initial data has been loaded successfully.");
            } else {
                System.out.println("Database already contains data. Skipping data initialization.");
            }
        }
    }
}
