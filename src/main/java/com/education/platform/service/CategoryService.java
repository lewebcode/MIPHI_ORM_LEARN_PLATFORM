package com.education.platform.service;

import com.education.platform.entity.Category;
import com.education.platform.exception.EntityNotFoundException;
import com.education.platform.repository.CategoryRepository;
import com.education.platform.repository.CourseRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryService {
    
    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    
    @Transactional
    public Category createCategory(String name, String description) {
        if (categoryRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Category with name " + name + " already exists");
        }
        
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        
        return categoryRepository.save(category);
    }
    
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }
    
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }
    
    @Transactional
    public Category updateCategory(Long id, String name, String description) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));
        
        // Проверяем уникальность имени, если оно изменяется
        if (name != null && !name.equals(category.getName())) {
            if (categoryRepository.findByName(name).isPresent()) {
                throw new IllegalArgumentException("Category with name " + name + " already exists");
            }
            category.setName(name);
        }
        
        if (description != null) {
            category.setDescription(description);
        }
        
        return categoryRepository.save(category);
    }
    
    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new EntityNotFoundException("Category not found with id: " + id);
        }
        
        // Проверяем, используется ли категория в курсах
        List<com.education.platform.entity.Course> coursesWithCategory = courseRepository.findByCategoryId(id);
        if (!coursesWithCategory.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot delete category: Category is used in " + coursesWithCategory.size() +
                    " course(s). Please reassign or delete the courses first."
            );
        }
        
        categoryRepository.deleteById(id);
    }
}





