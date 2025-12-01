package com.example.ideaapp.config;

import com.example.ideaapp.model.Category;
import com.example.ideaapp.model.Role;
import com.example.ideaapp.model.User;
import com.example.ideaapp.service.CategoryService;
import com.example.ideaapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData(UserService userService, CategoryService categoryService) {
        return new CommandLineRunner() {
            @Override
            public void run(String... args) throws Exception {
                // Initialize categories if not exist
                if (categoryService.getAllCategories().isEmpty()) {
                    categoryService.save(new Category("Retail Banking", "Ideas related to retail banking services"));
                    categoryService.save(new Category("Digital Banking", "Digital transformation and online banking"));
                    categoryService.save(new Category("SME Banking", "Small and Medium Enterprise banking solutions"));
                    categoryService.save(new Category("Corporate Banking", "Corporate and institutional banking"));
                    categoryService.save(new Category("Risk & Compliance", "Risk management and regulatory compliance"));
                    categoryService.save(new Category("Operational Efficiency", "Process improvements and cost optimization"));
                    categoryService.save(new Category("Customer Experience", "Customer service and experience enhancement"));
                    categoryService.save(new Category("Process Automation", "Automation and digitization of processes"));
                    categoryService.save(new Category("Others", "Other innovative ideas not covered in specific categories"));
                    System.out.println("Banking categories initialized");
                }
                
                // Create one admin user for initial setup only
                if (!userService.findByEmail("admin@icicibank.com").isPresent()) {
                    User admin = new User("System Admin", "admin@icicibank.com",
                            passwordEncoder.encode("admin123"), Role.INNOVATION);
                    admin.setDepartment("Innovation Team");
                    userService.save(admin);
                    System.out.println("Initial admin user created: admin@icicibank.com / admin123");
                }
            }
        };
    }
}
