package com.education.platform.mapper;

import com.education.platform.dto.TagDTO;
import com.education.platform.entity.Tag;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface TagMapper {
    
    @Named("toDTO")
    TagDTO toDTO(Tag tag);
    
    @IterableMapping(qualifiedByName = "toDTO")
    List<TagDTO> toDTOList(List<Tag> tags);
    
    @IterableMapping(qualifiedByName = "toDTO")
    Set<TagDTO> toDTOSet(Set<Tag> tags);
}

