package com.education.platform.mapper;

import com.education.platform.dto.CategoryDTO;
import com.education.platform.entity.Category;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    
    CategoryDTO toDTO(Category category);
    
    List<CategoryDTO> toDTOList(List<Category> categories);
}





