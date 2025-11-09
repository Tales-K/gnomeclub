package com.gnomeclub.controller;

import com.gnomeclub.entity.CharacterClass;
import com.gnomeclub.repository.CharacterClassRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
@Tag(name = "Classes", description = "D&D 5e character class data")
public class CharacterClassController {

    private final CharacterClassRepository characterClassRepository;

    @GetMapping
    @Operation(summary = "Get all classes")
    public List<CharacterClass> getAllClasses() {
        return characterClassRepository.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get class by ID")
    public ResponseEntity<CharacterClass> getClassById(@PathVariable Long id) {
        return characterClassRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/key/{key}")
    @Operation(summary = "Get class by key")
    public ResponseEntity<CharacterClass> getClassByKey(@PathVariable String key) {
        return characterClassRepository.findByKey(key)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/plugin/{pluginId}")
    @Operation(summary = "Get classes by plugin ID")
    public List<CharacterClass> getClassesByPlugin(@PathVariable Long pluginId) {
        return characterClassRepository.findByPluginId(pluginId);
    }
}
