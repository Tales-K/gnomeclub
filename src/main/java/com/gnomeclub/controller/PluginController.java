package com.gnomeclub.controller;

import com.gnomeclub.entity.Plugin;
import com.gnomeclub.repository.PluginRepository;
import com.gnomeclub.service.OrcbrewParserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/plugins")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Plugins", description = "Upload and manage orcbrew plugin files")
public class PluginController {

    private final OrcbrewParserService parserService;
    private final PluginRepository pluginRepository;

    @PostMapping("/upload")
    @Operation(summary = "Upload an orcbrew file", description = "Parses and stores all data from an orcbrew (.orcbrew) file")
    public ResponseEntity<Plugin> uploadOrcbrewFile(@RequestParam("file") MultipartFile file) throws Exception {
        log.info("Received file upload: {}", file.getOriginalFilename());
        Plugin plugin = parserService.parseAndSaveOrcbrewFile(file);
        return ResponseEntity.ok(plugin);
    }

    @GetMapping
    @Operation(summary = "List all plugins", description = "Returns a list of all uploaded plugins")
    public ResponseEntity<List<Plugin>> getAllPlugins() {
        log.info("Retrieving all plugins");
        return ResponseEntity.ok(pluginRepository.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get plugin by ID", description = "Returns a specific plugin by its ID")
    public ResponseEntity<Plugin> getPluginById(@PathVariable Long id) {
        log.info("Retrieving plugin with ID: {}", id);
        return pluginRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete plugin", description = "Deletes a plugin and all its related data")
    public ResponseEntity<Void> deletePlugin(@PathVariable Long id) {
        log.info("Deleting plugin with ID: {}", id);
        pluginRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
