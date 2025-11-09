package com.gnomeclub.controller;

import com.gnomeclub.entity.Background;
import com.gnomeclub.repository.BackgroundRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/backgrounds")
@RequiredArgsConstructor
@Tag(name = "Backgrounds", description = "D&D 5e background data")
public class BackgroundController {

    private final BackgroundRepository backgroundRepository;

    @GetMapping
    @Operation(summary = "Get all backgrounds")
    public List<Background> getAllBackgrounds() {
        return backgroundRepository.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get background by ID")
    public ResponseEntity<Background> getBackgroundById(@PathVariable Long id) {
        return backgroundRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/key/{key}")
    @Operation(summary = "Get background by key")
    public ResponseEntity<Background> getBackgroundByKey(@PathVariable String key) {
        return backgroundRepository.findByKey(key)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/plugin/{pluginId}")
    @Operation(summary = "Get backgrounds by plugin ID")
    public List<Background> getBackgroundsByPlugin(@PathVariable Long pluginId) {
        return backgroundRepository.findByPluginId(pluginId);
    }
}
