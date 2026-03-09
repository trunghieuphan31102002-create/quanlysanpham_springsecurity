package com.example.validationdemo.converter;

import com.example.validationdemo.model.Category;
import com.example.validationdemo.repository.CategoryRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class CategoryConverter implements Converter<String, Category> {

    private final CategoryRepository categoryRepository;

    public CategoryConverter(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Category convert(String id) {
        if (id == null || id.isEmpty()) return null;
        return categoryRepository.findById(Integer.parseInt(id)).orElse(null);
    }
}
