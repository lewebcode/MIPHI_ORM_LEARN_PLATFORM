package com.education.platform.service;

import com.education.platform.entity.User;
import com.education.platform.exception.EntityNotFoundException;
import com.education.platform.repository.CourseRepository;
import com.education.platform.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    
    @Transactional
    public User createUser(String name, String email, User.UserRole role) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("User with email " + email + " already exists");
        }
        
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        
        return userRepository.save(user);
    }
    
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public List<User> getUsersByRole(User.UserRole role) {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == role)
                .toList();
    }
    
    @Transactional
    public User updateUser(Long id, String name, String email) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
        
        if (email != null && !email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        if (name != null) {
            user.setName(name);
        }
        if (email != null) {
            user.setEmail(email);
        }
        
        return userRepository.save(user);
    }
    
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User not found with id: " + id);
        }
        
        // Проверяем, является ли пользователь преподавателем курсов
        List<com.education.platform.entity.Course> coursesTaught = courseRepository.findByTeacherId(id);
        if (!coursesTaught.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot delete user: User is a teacher of " + coursesTaught.size() +
                    " course(s). Please reassign or delete the courses first."
            );
        }
        
        userRepository.deleteById(id);
    }
}

