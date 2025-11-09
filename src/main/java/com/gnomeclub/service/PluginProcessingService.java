package com.gnomeclub.service;

import com.gnomeclub.entity.Plugin;
import com.gnomeclub.repository.PluginRepository;
import com.gnomeclub.service.mapper.EdnToJsonMapper;
import com.gnomeclub.service.parser.EntityParserService;
import com.gnomeclub.service.validator.JsonValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * Service for processing individual plugins in isolated transactions.
 * This allows MegaPak files to process multiple plugins where failures
 * in one plugin don't affect others.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PluginProcessingService {

    private final PluginRepository pluginRepository;
    private final EntityParserService entityParserService;
    private final EdnToJsonMapper mapper;
    private final JsonValidator validator;

    /**
     * Process a single plugin in a new transaction.
     * This isolates each plugin's processing so errors don't affect others.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Plugin processPluginInNewTransaction(Map<?, ?> pluginData, String name,
                                                String optionPackKey, String filename) {
        log.info("Processing plugin in new transaction: {}", name);

        // Create and save plugin
        Plugin plugin = createAndSavePlugin(pluginData, name, optionPackKey,
            "From " + filename, filename);

        // Parse all entities for this plugin
        parseAllEntities(pluginData, plugin);

        log.info("Successfully committed transaction for plugin: {}", name);
        return plugin;
    }

    /**
     * Create and save plugin entity with validated metadata.
     */
    private Plugin createAndSavePlugin(Map<?, ?> data, String name, String optionPackKey,
                                       String description, String filename) {
        Map<String, Object> metadata = mapper.convertToMap(data);
        log.debug("Validating plugin metadata for: {}", name);
        metadata = validator.validateMapForJsonb(metadata, "metadata", "Plugin:" + name);

        Plugin plugin = Plugin.builder()
                .name(name)
                .optionPackKey(optionPackKey)
                .description(description)
                .originalFilename(filename)
                .metadata(metadata)
                .build();

        plugin = pluginRepository.save(plugin);
        log.info("Saved plugin: {} with ID: {}", name, plugin.getId());
        return plugin;
    }

    /**
     * Parse all entity types from EDN data.
     */
    private void parseAllEntities(Map<?, ?> data, Plugin plugin) {
        entityParserService.parseRaces(data, plugin);
        entityParserService.parseClasses(data, plugin);
        entityParserService.parseSpells(data, plugin);
        entityParserService.parseFeats(data, plugin);
        entityParserService.parseBackgrounds(data, plugin);
        entityParserService.parseItems(data, plugin);
    }
}

