package com.gnomeclub.controller;

import com.gnomeclub.entity.Item;
import com.gnomeclub.repository.ItemRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
@Tag(name = "Items", description = "D&D 5e item/equipment data")
public class ItemController {

    private final ItemRepository itemRepository;

    @GetMapping
    @Operation(summary = "Get all items")
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get item by ID")
    public ResponseEntity<Item> getItemById(@PathVariable Long id) {
        return itemRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/key/{key}")
    @Operation(summary = "Get item by key")
    public ResponseEntity<Item> getItemByKey(@PathVariable String key) {
        return itemRepository.findByKey(key)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Get items by type")
    public List<Item> getItemsByType(@PathVariable String type) {
        return itemRepository.findByType(type);
    }

    @GetMapping("/plugin/{pluginId}")
    @Operation(summary = "Get items by plugin ID")
    public List<Item> getItemsByPlugin(@PathVariable Long pluginId) {
        return itemRepository.findByPluginId(pluginId);
    }
}
