package com.gnomeclub.controller;

import com.gnomeclub.entity.Spell;
import com.gnomeclub.repository.SpellRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/spells")
@RequiredArgsConstructor
@Tag(name = "Spells", description = "D&D 5e spell data")
public class SpellController {

    private final SpellRepository spellRepository;

    @GetMapping
    @Operation(summary = "Get all spells")
    public List<Spell> getAllSpells() {
        return spellRepository.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get spell by ID")
    public ResponseEntity<Spell> getSpellById(@PathVariable Long id) {
        return spellRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/key/{key}")
    @Operation(summary = "Get spell by key")
    public ResponseEntity<Spell> getSpellByKey(@PathVariable String key) {
        return spellRepository.findByKey(key)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/level/{level}")
    @Operation(summary = "Get spells by level")
    public List<Spell> getSpellsByLevel(@PathVariable Integer level) {
        return spellRepository.findByLevel(level);
    }

    @GetMapping("/plugin/{pluginId}")
    @Operation(summary = "Get spells by plugin ID")
    public List<Spell> getSpellsByPlugin(@PathVariable Long pluginId) {
        return spellRepository.findByPluginId(pluginId);
    }
}
