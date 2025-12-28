package com.education.platform.service;

import com.education.platform.entity.Tag;
import com.education.platform.exception.EntityNotFoundException;
import com.education.platform.repository.TagRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TagService {
    
    private final TagRepository tagRepository;
    
    @Transactional
    public Tag createTag(String name) {
        if (tagRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Tag with name " + name + " already exists");
        }
        
        Tag tag = new Tag();
        tag.setName(name);
        
        return tagRepository.save(tag);
    }
    
    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }
    
    public Optional<Tag> getTagById(Long id) {
        return tagRepository.findById(id);
    }
    
    @SuppressWarnings("unused")
    public Optional<Tag> getTagByName(String name) {
        return tagRepository.findByName(name);
    }
    
    @Transactional
    public Tag updateTag(Long id, String name) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tag not found with id: " + id));
        
        if (name != null && !name.equals(tag.getName())) {
            if (tagRepository.findByName(name).isPresent()) {
                throw new IllegalArgumentException("Tag with name " + name + " already exists");
            }
            tag.setName(name);
        }
        
        return tagRepository.save(tag);
    }
    
    @Transactional
    public void deleteTag(Long id) {
        if (!tagRepository.existsById(id)) {
            throw new EntityNotFoundException("Tag not found with id: " + id);
        }
        
        tagRepository.deleteById(id);
    }
}

