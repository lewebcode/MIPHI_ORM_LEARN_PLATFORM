package com.education.platform.mapper;

import com.education.platform.dto.ProfileDTO;
import com.education.platform.entity.Profile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProfileMapper {
    
    @Mapping(target = "userId", source = "user.id")
    ProfileDTO toDTO(Profile profile);
}

