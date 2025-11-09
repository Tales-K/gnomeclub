package com.gnomeclub.service;

import com.gnomeclub.entity.Plugin;
import com.gnomeclub.repository.PluginRepository;
import com.gnomeclub.service.mapper.EdnToJsonMapper;
import com.gnomeclub.service.parser.EntityParserService;
import com.gnomeclub.service.validator.JsonValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import us.bpsm.edn.parser.Parseable;
import us.bpsm.edn.parser.Parser;
import us.bpsm.edn.parser.Parsers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

/**
 * Main service for parsing .orcbrew files and saving to database.
 * Delegates to specialized services for entity parsing, mapping, and validation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrcbrewParserService {

    private final PluginRepository pluginRepository;
    private final EntityParserService entityParserService;
    private final EdnToJsonMapper mapper;
    private final JsonValidator validator;
    private final PluginProcessingService pluginProcessingService;

    @Transactional
    public Plugin parseAndSaveOrcbrewFile(MultipartFile file) throws IOException {
        log.info("Starting to parse orcbrew file: {}", file.getOriginalFilename());

        String content = preprocessContent(file);
        Map<?, ?> data = parseEdnContent(content);

        // Debug: log EDN map keys to understand structure
        log.debug("EDN map top-level keys: {}", data.keySet());

        // Check if this is a single plugin or a MegaPak (collection of plugins)
        String name = mapper.extractString(data, ":name");
        String optionPackKey = mapper.extractString(data, ":orcpub.dnd.e5/key");

        // If name and key are not found, this might be a MegaPak file
        if (name == null || optionPackKey == null) {
            log.info("No :name or :orcpub.dnd.e5/key found. Checking if this is a MegaPak file...");
            log.info("Available top-level keys: {}", data.keySet());

            // Check if the first entry looks like a plugin (has :orcpub.dnd.e5/races, etc.)
            if (!data.isEmpty()) {
                Object firstValue = data.values().iterator().next();
                if (firstValue instanceof Map) {
                    Map<?, ?> firstPlugin = (Map<?, ?>) firstValue;
                    boolean hasPluginData = firstPlugin.containsKey(mapper.keyword("orcpub.dnd.e5/races")) ||
                                          firstPlugin.containsKey(mapper.keyword("orcpub.dnd.e5/classes")) ||
                                          firstPlugin.containsKey(mapper.keyword("orcpub.dnd.e5/spells"));

                    if (hasPluginData) {
                        log.info("Detected MegaPak file with {} plugins", data.size());
                        return parseMegaPackFile(data, file.getOriginalFilename());
                    }
                }
            }

            log.error("Failed to extract plugin metadata and file doesn't appear to be a MegaPak");
            log.error("Available keys in EDN map: {}", data.keySet());
            throw new IllegalArgumentException("Could not extract plugin data from orcbrew file. The file may be malformed.");
        }

        // Single plugin file - proceed normally
        return parseSinglePlugin(data, name, optionPackKey, file.getOriginalFilename());
    }

    /**
     * Parse a single plugin from EDN data.
     */
    private Plugin parseSinglePlugin(Map<?, ?> data, String name, String optionPackKey, String filename) {
        String description = mapper.extractString(data, ":description");

        log.info("Processing single plugin: {} (key: {})", name, optionPackKey);

        // Check if plugin already exists
        Optional<Plugin> existingPlugin = pluginRepository.findByOptionPackKey(optionPackKey);
        if (existingPlugin.isPresent()) {
            log.info("Plugin already exists: {}", optionPackKey);
            return existingPlugin.get();
        }

        // Create and save plugin
        Plugin plugin = createAndSavePlugin(data, name, optionPackKey, description, filename);

        // Parse all entities
        parseAllEntities(data, plugin);

        log.info("Finished parsing single plugin: {}", name);
        return plugin;
    }

    /**
     * Parse a MegaPak file containing multiple plugins.
     * Returns the first plugin parsed (for compatibility with return type).
     */
    private Plugin parseMegaPackFile(Map<?, ?> megaPackData, String filename) {
        log.info("Parsing MegaPak file with {} books/plugins", megaPackData.size());

        Plugin firstPlugin = null;
        int successCount = 0;
        int errorCount = 0;

        for (Map.Entry<?, ?> entry : megaPackData.entrySet()) {
            String bookName = mapper.keywordToString(entry.getKey());

            try {
                if (!(entry.getValue() instanceof Map)) {
                    log.warn("Skipping non-map entry: {}", bookName);
                    continue;
                }

                Map<?, ?> pluginData = (Map<?, ?>) entry.getValue();

                // Use book name as both name and key
                String optionPackKey = bookName.toLowerCase().replace(" ", "-").replace("'", "");

                log.info("Processing plugin from MegaPak: {}", bookName);

                // Check if this plugin already exists
                Optional<Plugin> existingPlugin = pluginRepository.findByOptionPackKey(optionPackKey);
                if (existingPlugin.isPresent()) {
                    log.info("Plugin already exists, skipping: {}", bookName);
                    if (firstPlugin == null) {
                        firstPlugin = existingPlugin.get();
                    }
                    continue;
                }

                // Process plugin in separate transaction to isolate errors
                Plugin plugin = pluginProcessingService.processPluginInNewTransaction(
                    pluginData, bookName, optionPackKey, filename);

                if (firstPlugin == null) {
                    firstPlugin = plugin;
                }

                successCount++;
                log.info("Successfully processed plugin: {}", bookName);

            } catch (Exception e) {
                errorCount++;
                log.error("Error processing plugin '{}': {}", bookName, e.getMessage(), e);
                // Continue processing other plugins despite this error
            }
        }

        log.info("MegaPak processing complete. Success: {}, Errors: {}", successCount, errorCount);

        if (firstPlugin == null) {
            throw new IllegalArgumentException("Failed to process any plugins from MegaPak file");
        }

        return firstPlugin;
    }

    /**
     * Preprocess file content: strip BOM, replace special EDN values.
     */
    private String preprocessContent(MultipartFile file) throws IOException {
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);

        // Strip BOM (Byte Order Mark) if present
        if (content.startsWith("\uFEFF")) {
            content = content.substring(1);
            log.info("Stripped BOM character from file content");
        }

        // Replace EDN special values that edn-java doesn't support by default
        content = content.replace("##NaN", "nil");
        content = content.replace("##Inf", "nil");
        content = content.replace("##-Inf", "nil");

        return content;
    }

    /**
     * Parse EDN content into a Map.
     */
    private Map<?, ?> parseEdnContent(String content) {
        Parseable parseable = Parsers.newParseable(content);
        Parser parser = Parsers.newParser(Parsers.defaultConfiguration());
        Object parsed = parser.nextValue(parseable);
        return (Map<?, ?>) parsed;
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

