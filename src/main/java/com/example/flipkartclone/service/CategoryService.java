package com.example.flipkartclone.service;

import com.example.flipkartclone.dto.CategoryDTO;
import com.example.flipkartclone.entity.Category;
import com.example.flipkartclone.exception.BadRequestException;
import com.example.flipkartclone.exception.ResourceNotFoundException;
import com.example.flipkartclone.repository.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {
    private static final Logger logger = LoggerFactory.getLogger(CategoryService.class);

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    public List<CategoryDTO> getAllCategories() {
        logger.info("Fetching all categories");
        return categoryRepository.findByActiveTrue()
                .stream()
                .map(cat -> modelMapper.map(cat, CategoryDTO.class))
                .collect(Collectors.toList());
    }

    public CategoryDTO getCategoryById(Long id) {
        logger.info("Fetching category with id: {}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        if (!category.getActive()) {
            throw new ResourceNotFoundException("Category not available");
        }

        return modelMapper.map(category, CategoryDTO.class);
    }

    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        logger.info("Creating new category: {}", categoryDTO.getName());

        if (categoryRepository.findBySlug(categoryDTO.getSlug()).isPresent()) {
            throw new BadRequestException("Category with slug already exists: " + categoryDTO.getSlug());
        }

        Category category = modelMapper.map(categoryDTO, Category.class);
        category = categoryRepository.save(category);

        logger.info("Category created successfully with id: {}", category.getId());
        return modelMapper.map(category, CategoryDTO.class);
    }

    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        logger.info("Updating category with id: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        if (categoryDTO.getName() != null) {
            category.setName(categoryDTO.getName());
        }
        if (categoryDTO.getDescription() != null) {
            category.setDescription(categoryDTO.getDescription());
        }
        if (categoryDTO.getImageUrl() != null) {
            category.setImageUrl(categoryDTO.getImageUrl());
        }

        category = categoryRepository.save(category);

        logger.info("Category updated successfully with id: {}", category.getId());
        return modelMapper.map(category, CategoryDTO.class);
    }

    public void deleteCategory(Long id) {
        logger.info("Deleting category with id: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        category.setActive(false);
        categoryRepository.save(category);

        logger.info("Category deleted successfully with id: {}", id);
    }
}

