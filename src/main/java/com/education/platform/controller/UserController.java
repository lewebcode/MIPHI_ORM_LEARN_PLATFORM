package com.education.platform.controller;

import com.education.platform.dto.UserDTO;
import com.education.platform.entity.User;
import com.education.platform.mapper.UserMapper;
import com.education.platform.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    private final UserMapper userMapper;
    
    @PostMapping
    public ResponseEntity<UserDTO> createUser(@RequestBody CreateUserRequest request) {
        User user = userService.createUser(request.name(), request.email(), request.role());
        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toDTO(user));
    }
    
    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers(@RequestParam(required = false) User.UserRole role) {
        List<UserDTO> users;
        if (role != null) {
            users = userMapper.toDTOList(userService.getUsersByRole(role));
        } else {
            users = userMapper.toDTOList(userService.getAllUsers());
        }
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/search")
    public ResponseEntity<UserDTO> getUserByEmail(@RequestParam String email) {
        return userService.getUserByEmail(email)
                .map(userMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(userMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest request) {
        User user = userService.updateUser(id, request.name(), request.email());
        return ResponseEntity.ok(userMapper.toDTO(user));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
    
    public record CreateUserRequest(String name, String email, User.UserRole role) {}
    public record UpdateUserRequest(String name, String email) {}
}

