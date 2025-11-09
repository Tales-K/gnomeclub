package com.gnomeclub.controller;

import com.gnomeclub.entity.Feat;
import com.gnomeclub.repository.FeatRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feats")
@RequiredArgsConstructor
@Tag(name = "Feats", description = "D&D 5e feat data")
public class FeatController {

    private final FeatRepository featRepository;

    @GetMapping
    @Operation(summary = "Get all feats")
    public List<Feat> getAllFeats() {
        return featRepository.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get feat by ID")
    public ResponseEntity<Feat> getFeatById(@PathVariable Long id) {
        return featRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/key/{key}")
    @Operation(summary = "Get feat by key")
    public ResponseEntity<Feat> getFeatByKey(@PathVariable String key) {
        return featRepository.findByKey(key)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/plugin/{pluginId}")
    @Operation(summary = "Get feats by plugin ID")
    public List<Feat> getFeatsByPlugin(@PathVariable Long pluginId) {
        return featRepository.findByPluginId(pluginId);
    }
}
