package com.education.platform.controller;

import com.education.platform.dto.TagDTO;
import com.education.platform.mapper.TagMapper;
import com.education.platform.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {
    
    private final TagService tagService;
    private final TagMapper tagMapper;
    
    @PostMapping
    public ResponseEntity<TagDTO> createTag(@RequestBody CreateTagRequest request) {
        var tag = tagService.createTag(request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(tagMapper.toDTO(tag));
    }
    
    @GetMapping
    public ResponseEntity<List<TagDTO>> getAllTags() {
        return ResponseEntity.ok(tagMapper.toDTOList(tagService.getAllTags()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TagDTO> getTagById(@PathVariable Long id) {
        return tagService.getTagById(id)
                .map(tagMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TagDTO> updateTag(@PathVariable Long id, @RequestBody UpdateTagRequest request) {
        var tag = tagService.updateTag(id, request.name());
        return ResponseEntity.ok(tagMapper.toDTO(tag));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return ResponseEntity.noContent().build();
    }
    
    public record CreateTagRequest(String name) {}
    public record UpdateTagRequest(String name) {}
}

