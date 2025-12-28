package com.education.platform.controller;

import com.education.platform.dto.ProfileDTO;
import com.education.platform.mapper.ProfileMapper;
import com.education.platform.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileController {
    
    private final ProfileService profileService;
    private final ProfileMapper profileMapper;
    
    @PostMapping("/user/{userId}")
    public ResponseEntity<ProfileDTO> createProfile(@PathVariable Long userId, 
                                                   @RequestBody CreateProfileRequest request) {
        var profile = profileService.createProfile(
                userId,
                request.bio(),
                request.avatarUrl(),
                request.phone(),
                request.address()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(profileMapper.toDTO(profile));
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<ProfileDTO> getProfileByUserId(@PathVariable Long userId) {
        return profileService.getProfileByUserId(userId)
                .map(profileMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProfileDTO> getProfileById(@PathVariable Long id) {
        return profileService.getProfileById(id)
                .map(profileMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/user/{userId}")
    public ResponseEntity<ProfileDTO> updateProfile(@PathVariable Long userId,
                                                    @RequestBody UpdateProfileRequest request) {
        var profile = profileService.updateProfile(
                userId,
                request.bio(),
                request.avatarUrl(),
                request.phone(),
                request.address()
        );
        return ResponseEntity.ok(profileMapper.toDTO(profile));
    }
    
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long userId) {
        profileService.deleteProfile(userId);
        return ResponseEntity.noContent().build();
    }
    
    public record CreateProfileRequest(String bio, String avatarUrl, String phone, String address) {}
    public record UpdateProfileRequest(String bio, String avatarUrl, String phone, String address) {}
}

