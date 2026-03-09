package com.example.validationdemo.config;

import com.example.validationdemo.model.Category;
import com.example.validationdemo.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public void run(String... args) throws Exception {
        if (categoryRepository.count() == 0) {
            categoryRepository.save(createCategory("Điện thoại"));
            categoryRepository.save(createCategory("Laptop"));
            categoryRepository.save(createCategory("Máy tính bảng"));
            categoryRepository.save(createCategory("Phụ kiện"));
        }
    }

    private Category createCategory(String name) {
        Category c = new Category();
        c.setName(name);
        return c;
    }
}
