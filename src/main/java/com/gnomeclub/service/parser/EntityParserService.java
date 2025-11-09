package com.gnomeclub.service.parser;

import com.gnomeclub.entity.*;
import com.gnomeclub.repository.*;
import com.gnomeclub.service.mapper.EdnToJsonMapper;
import com.gnomeclub.service.validator.JsonValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service for parsing D&D entities (Races, Classes, Spells, etc.) from EDN data.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EntityParserService {

    private final RaceRepository raceRepository;
    private final CharacterClassRepository characterClassRepository;
    private final SpellRepository spellRepository;
    private final FeatRepository featRepository;
    private final BackgroundRepository backgroundRepository;
    private final ItemRepository itemRepository;
    private final EdnToJsonMapper mapper;
    private final JsonValidator validator;

    public void parseRaces(Map<?, ?> data, Plugin plugin) {
        Object racesObj = data.get(mapper.keyword("orcpub.dnd.e5/races"));
        if (racesObj instanceof Map) {
            Map<?, ?> races = (Map<?, ?>) racesObj;

            for (Map.Entry<?, ?> entry : races.entrySet()) {
                try {
                    Map<?, ?> raceData = (Map<?, ?>) entry.getValue();
                    String raceKey = mapper.keywordToString(entry.getKey());
                    String raceName = mapper.extractString(raceData, ":name");

                    log.debug("Parsing race: {} (key: {})", raceName, raceKey);

                    Map<String, Integer> abilityBonuses = mapper.extractAbilityBonuses(raceData);
                    if (abilityBonuses != null) {
                        validator.validateMapForJsonb((Map<String, Object>) (Object) abilityBonuses, "abilityBonuses", "Race:" + raceName);
                    }

                    Race race = Race.builder()
                            .name(raceName)
                            .key(raceKey)
                            .plugin(plugin)
                            .description(mapper.extractString(raceData, ":description"))
                            .abilityBonuses(abilityBonuses)
                            .traits(validator.validateListForJsonb(mapper.extractList(raceData, ":traits"), "traits", "Race:" + raceName))
                            .modifiers(validator.validateListForJsonb(mapper.extractList(raceData, ":modifiers"), "modifiers", "Race:" + raceName))
                            .selections(validator.validateListForJsonb(mapper.extractList(raceData, ":selections"), "selections", "Race:" + raceName))
                            .speed(mapper.extractInteger(raceData, ":speed"))
                            .size(mapper.extractString(raceData, ":size"))
                            .darkvision(mapper.extractInteger(raceData, ":darkvision"))
                            .languages(validator.validateListForJsonb(mapper.extractStringList(raceData, ":languages"), "languages", "Race:" + raceName))
                            .homebrew(mapper.extractBoolean(raceData, ":homebrew"))
                            .source(mapper.extractString(raceData, ":source"))
                            .page(mapper.extractInteger(raceData, ":page"))
                            .build();
                    raceRepository.save(race);
                    log.debug("Successfully saved race: {}", raceName);
                } catch (Exception e) {
                    log.error("Error parsing race: {}", entry.getKey(), e);
                }
            }
        }
    }

    public void parseClasses(Map<?, ?> data, Plugin plugin) {
        Object classesObj = data.get(mapper.keyword("orcpub.dnd.e5/classes"));
        if (classesObj instanceof Map) {
            Map<?, ?> classes = (Map<?, ?>) classesObj;
            log.info("Parsing {} classes", classes.size());

            for (Map.Entry<?, ?> entry : classes.entrySet()) {
                try {
                    Map<?, ?> classData = (Map<?, ?>) entry.getValue();
                    String classKey = mapper.keywordToString(entry.getKey());
                    String className = mapper.extractString(classData, ":name");

                    log.debug("Parsing class: {} (key: {})", className, classKey);

                    Map<Integer, List<Map<String, Object>>> levelFeatures = mapper.extractLevelFeatures(classData);
                    if (levelFeatures != null) {
                        validator.validateMapForJsonb((Map<String, Object>) (Object) levelFeatures, "levelFeatures", "Class:" + className);
                    }

                    CharacterClass characterClass = CharacterClass.builder()
                            .name(className)
                            .key(classKey)
                            .plugin(plugin)
                            .hitDie(mapper.extractInteger(classData, ":hit-die"))
                            .spellcastingAbility(mapper.extractString(classData, ":spellcasting-ability"))
                            .spellListKey(mapper.extractString(classData, ":spell-list-key"))
                            .levelFeatures(levelFeatures)
                            .modifiers(validator.validateListForJsonb(mapper.extractList(classData, ":modifiers"), "modifiers", "Class:" + className))
                            .selections(validator.validateListForJsonb(mapper.extractList(classData, ":selections"), "selections", "Class:" + className))
                            .armorProficiencies(validator.validateListForJsonb(mapper.extractStringList(classData, ":armor-proficiencies"), "armorProficiencies", "Class:" + className))
                            .weaponProficiencies(validator.validateListForJsonb(mapper.extractStringList(classData, ":weapon-proficiencies"), "weaponProficiencies", "Class:" + className))
                            .savingThrowProficiencies(validator.validateListForJsonb(mapper.extractStringList(classData, ":saving-throw-proficiencies"), "savingThrowProficiencies", "Class:" + className))
                            .skillOptions(validator.validateMapForJsonb(mapper.extractMap(classData, ":skill-options"), "skillOptions", "Class:" + className))
                            .homebrew(mapper.extractBoolean(classData, ":homebrew"))
                            .source(mapper.extractString(classData, ":source"))
                            .page(mapper.extractInteger(classData, ":page"))
                            .build();
                    characterClassRepository.save(characterClass);
                    log.debug("Successfully saved class: {}", className);
                } catch (Exception e) {
                    log.error("Error parsing class: {}", entry.getKey(), e);
                }
            }
        }
    }

    public void parseSpells(Map<?, ?> data, Plugin plugin) {
        Object spellsObj = data.get(mapper.keyword("orcpub.dnd.e5/spells"));
        if (spellsObj instanceof Map) {
            Map<?, ?> spells = (Map<?, ?>) spellsObj;

            for (Map.Entry<?, ?> entry : spells.entrySet()) {
                try {
                    Map<?, ?> spellData = (Map<?, ?>) entry.getValue();
                    String spellKey = mapper.keywordToString(entry.getKey());
                    String spellName = mapper.extractString(spellData, ":name");

                    log.debug("Parsing spell: {} (key: {})", spellName, spellKey);

                    Spell spell = Spell.builder()
                            .name(spellName)
                            .key(spellKey)
                            .plugin(plugin)
                            .level(mapper.extractInteger(spellData, ":level"))
                            .school(mapper.extractString(spellData, ":school"))
                            .castingTime(mapper.extractString(spellData, ":casting-time"))
                            .range(mapper.extractString(spellData, ":range"))
                            .components(mapper.extractString(spellData, ":components"))
                            .duration(mapper.extractString(spellData, ":duration"))
                            .concentration(mapper.extractBoolean(spellData, ":concentration"))
                            .ritual(mapper.extractBoolean(spellData, ":ritual"))
                            .description(mapper.extractString(spellData, ":description"))
                            .higherLevel(mapper.extractString(spellData, ":higher-level"))
                            .spellLists(validator.validateListForJsonb(mapper.extractStringList(spellData, ":spell-lists"), "spellLists", "Spell:" + spellName))
                            .modifiers(validator.validateListForJsonb(mapper.extractList(spellData, ":modifiers"), "modifiers", "Spell:" + spellName))
                            .homebrew(mapper.extractBoolean(spellData, ":homebrew"))
                            .source(mapper.extractString(spellData, ":source"))
                            .page(mapper.extractInteger(spellData, ":page"))
                            .build();
                    spellRepository.save(spell);
                    log.debug("Successfully saved spell: {}", spellName);
                } catch (Exception e) {
                    log.error("Error parsing spell: {}", entry.getKey(), e);
                }
            }
        }
    }

    public void parseFeats(Map<?, ?> data, Plugin plugin) {
        Object featsObj = data.get(mapper.keyword("orcpub.dnd.e5/feats"));
        if (featsObj instanceof Map) {
            Map<?, ?> feats = (Map<?, ?>) featsObj;

            for (Map.Entry<?, ?> entry : feats.entrySet()) {
                try {
                    Map<?, ?> featData = (Map<?, ?>) entry.getValue();
                    String featKey = mapper.keywordToString(entry.getKey());
                    String featName = mapper.extractString(featData, ":name");

                    log.debug("Parsing feat: {} (key: {})", featName, featKey);

                    Feat feat = Feat.builder()
                            .name(featName)
                            .key(featKey)
                            .plugin(plugin)
                            .description(mapper.extractString(featData, ":description"))
                            .prerequisites(validator.validateMapForJsonb(mapper.extractMap(featData, ":prerequisites"), "prerequisites", "Feat:" + featName))
                            .modifiers(validator.validateListForJsonb(mapper.extractList(featData, ":modifiers"), "modifiers", "Feat:" + featName))
                            .selections(validator.validateListForJsonb(mapper.extractList(featData, ":selections"), "selections", "Feat:" + featName))
                            .homebrew(mapper.extractBoolean(featData, ":homebrew"))
                            .source(mapper.extractString(featData, ":source"))
                            .page(mapper.extractInteger(featData, ":page"))
                            .build();
                    featRepository.save(feat);
                    log.debug("Successfully saved feat: {}", featName);
                } catch (Exception e) {
                    log.error("Error parsing feat: {}", entry.getKey(), e);
                }
            }
        }
    }

    public void parseBackgrounds(Map<?, ?> data, Plugin plugin) {
        Object backgroundsObj = data.get(mapper.keyword("orcpub.dnd.e5/backgrounds"));
        if (backgroundsObj instanceof Map) {
            Map<?, ?> backgrounds = (Map<?, ?>) backgroundsObj;

            for (Map.Entry<?, ?> entry : backgrounds.entrySet()) {
                try {
                    Map<?, ?> bgData = (Map<?, ?>) entry.getValue();
                    String bgKey = mapper.keywordToString(entry.getKey());
                    String bgName = mapper.extractString(bgData, ":name");

                    log.debug("Parsing background: {} (key: {})", bgName, bgKey);

                    Background background = Background.builder()
                            .name(bgName)
                            .key(bgKey)
                            .plugin(plugin)
                            .description(mapper.extractString(bgData, ":description"))
                            .skillProficiencies(validator.validateListForJsonb(mapper.extractStringList(bgData, ":skill-proficiencies"), "skillProficiencies", "Background:" + bgName))
                            .toolProficiencies(validator.validateListForJsonb(mapper.extractStringList(bgData, ":tool-proficiencies"), "toolProficiencies", "Background:" + bgName))
                            .languages(validator.validateListForJsonb(mapper.extractStringList(bgData, ":languages"), "languages", "Background:" + bgName))
                            .equipment(validator.validateListForJsonb(mapper.extractList(bgData, ":equipment"), "equipment", "Background:" + bgName))
                            .featureName(mapper.extractString(bgData, ":feature-name"))
                            .featureDescription(mapper.extractString(bgData, ":feature-description"))
                            .modifiers(validator.validateListForJsonb(mapper.extractList(bgData, ":modifiers"), "modifiers", "Background:" + bgName))
                            .homebrew(mapper.extractBoolean(bgData, ":homebrew"))
                            .source(mapper.extractString(bgData, ":source"))
                            .page(mapper.extractInteger(bgData, ":page"))
                            .build();
                    backgroundRepository.save(background);
                    log.debug("Successfully saved background: {}", bgName);
                } catch (Exception e) {
                    log.error("Error parsing background: {}", entry.getKey(), e);
                }
            }
        }
    }

    public void parseItems(Map<?, ?> data, Plugin plugin) {
        Object itemsObj = data.get(mapper.keyword("orcpub.dnd.e5/items"));
        if (itemsObj instanceof Map) {
            Map<?, ?> items = (Map<?, ?>) itemsObj;

            for (Map.Entry<?, ?> entry : items.entrySet()) {
                try {
                    Map<?, ?> itemData = (Map<?, ?>) entry.getValue();
                    String itemKey = mapper.keywordToString(entry.getKey());
                    String itemName = mapper.extractString(itemData, ":name");

                    log.debug("Parsing item: {} (key: {})", itemName, itemKey);

                    Item item = Item.builder()
                            .name(itemName)
                            .key(itemKey)
                            .plugin(plugin)
                            .type(mapper.extractString(itemData, ":type"))
                            .subtype(mapper.extractString(itemData, ":subtype"))
                            .rarity(mapper.extractString(itemData, ":rarity"))
                            .attunement(mapper.extractBoolean(itemData, ":attunement"))
                            .costValue(mapper.extractDouble(itemData, ":cost-value"))
                            .costUnit(mapper.extractString(itemData, ":cost-unit"))
                            .weight(mapper.extractDouble(itemData, ":weight"))
                            .description(mapper.extractString(itemData, ":description"))
                            .weaponProperties(validator.validateMapForJsonb(mapper.extractMap(itemData, ":weapon-properties"), "weaponProperties", "Item:" + itemName))
                            .armorProperties(validator.validateMapForJsonb(mapper.extractMap(itemData, ":armor-properties"), "armorProperties", "Item:" + itemName))
                            .modifiers(validator.validateListForJsonb(mapper.extractList(itemData, ":modifiers"), "modifiers", "Item:" + itemName))
                            .homebrew(mapper.extractBoolean(itemData, ":homebrew"))
                            .source(mapper.extractString(itemData, ":source"))
                            .page(mapper.extractInteger(itemData, ":page"))
                            .build();
                    itemRepository.save(item);
                    log.debug("Successfully saved item: {}", itemName);
                } catch (Exception e) {
                    log.error("Error parsing item: {}", entry.getKey(), e);
                }
            }
        }
    }
}

