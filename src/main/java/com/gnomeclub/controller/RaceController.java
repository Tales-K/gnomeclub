package com.gnomeclub.controller;

import com.gnomeclub.entity.Race;
import com.gnomeclub.repository.RaceRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/races")
@RequiredArgsConstructor
@Tag(name = "Races", description = "D&D 5e race data")
public class RaceController {

    private final RaceRepository raceRepository;

    @GetMapping
    @Operation(summary = "Get all races")
    public List<Race> getAllRaces() {
        return raceRepository.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get race by ID")
    public ResponseEntity<Race> getRaceById(@PathVariable Long id) {
        return raceRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/key/{key}")
    @Operation(summary = "Get race by key")
    public ResponseEntity<Race> getRaceByKey(@PathVariable String key) {
        return raceRepository.findByKey(key)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/plugin/{pluginId}")
    @Operation(summary = "Get races by plugin ID")
    public List<Race> getRacesByPlugin(@PathVariable Long pluginId) {
        return raceRepository.findByPluginId(pluginId);
    }
}
