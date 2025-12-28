package com.education.platform.mapper;

import com.education.platform.dto.UserDTO;
import com.education.platform.entity.User;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    
    UserDTO toDTO(User user);
    
    List<UserDTO> toDTOList(List<User> users);
}



