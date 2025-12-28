package com.education.platform.service;

import com.education.platform.entity.Profile;
import com.education.platform.entity.User;
import com.education.platform.exception.EntityNotFoundException;
import com.education.platform.repository.ProfileRepository;
import com.education.platform.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProfileService {
    
    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public Profile createProfile(Long userId, String bio, String avatarUrl, String phone, String address) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));
        
        // Проверяем, нет ли уже профиля у пользователя
        if (user.getProfile() != null) {
            throw new IllegalArgumentException("User already has a profile");
        }
        
        Profile profile = new Profile();
        profile.setUser(user);
        profile.setBio(bio);
        profile.setAvatarUrl(avatarUrl);
        profile.setPhone(phone);
        profile.setAddress(address);
        
        // Profile является владеющей стороной связи, поэтому просто сохраняем его
        // User.profile обновится автоматически благодаря двусторонней связи
        return profileRepository.save(profile);
    }
    
    public Optional<Profile> getProfileByUserId(Long userId) {
        return userRepository.findById(userId)
                .map(User::getProfile);
    }
    
    public Optional<Profile> getProfileById(Long id) {
        return profileRepository.findById(id);
    }
    
    @Transactional
    public Profile updateProfile(Long userId, String bio, String avatarUrl, String phone, String address) {
        Profile profile = getProfileByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Profile not found for user with id: " + userId));
        
        if (bio != null) {
            profile.setBio(bio);
        }
        if (avatarUrl != null) {
            profile.setAvatarUrl(avatarUrl);
        }
        if (phone != null) {
            profile.setPhone(phone);
        }
        if (address != null) {
            profile.setAddress(address);
        }
        
        return profileRepository.save(profile);
    }
    
    @Transactional
    public void deleteProfile(Long userId) {
        Profile profile = getProfileByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Profile not found for user with id: " + userId));
        
        // Удаляем профиль, каскадное удаление настроено на стороне User
        profileRepository.delete(profile);
    }
}

