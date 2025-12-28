package com.education.platform.controller;

import com.education.platform.dto.CategoryDTO;
import com.education.platform.mapper.CategoryMapper;
import com.education.platform.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    
    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;
    
    @PostMapping
    public ResponseEntity<CategoryDTO> createCategory(@RequestBody CreateCategoryRequest request) {
        var category = categoryService.createCategory(request.name(), request.description());
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryMapper.toDTO(category));
    }
    
    @GetMapping
    public ResponseEntity<List<CategoryDTO>> getAllCategories() {
        return ResponseEntity.ok(categoryMapper.toDTOList(categoryService.getAllCategories()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDTO> getCategoryById(@PathVariable Long id) {
        return categoryService.getCategoryById(id)
                .map(categoryMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CategoryDTO> updateCategory(@PathVariable Long id, 
                                                    @RequestBody UpdateCategoryRequest request) {
        var category = categoryService.updateCategory(id, request.name(), request.description());
        return ResponseEntity.ok(categoryMapper.toDTO(category));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
    
    public record CreateCategoryRequest(String name, String description) {}
    public record UpdateCategoryRequest(String name, String description) {}
}


