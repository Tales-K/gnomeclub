package com.gnomeclub.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

import java.util.List;
import java.util.Map;

@Entity
@Table(name = "character_classes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "class_key", nullable = false)
    private String key;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plugin_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Plugin plugin;

    @Column(name = "hit_die")
    private Integer hitDie;

    @Column(name = "spellcasting_ability")
    private String spellcastingAbility;

    @Column(name = "spell_list_key")
    private String spellListKey;

    // Store level features as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "level_features", columnDefinition = "jsonb")
    private Map<Integer, List<Map<String, Object>>> levelFeatures;

    // Store modifiers as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "modifiers", columnDefinition = "jsonb")
    private List<Map<String, Object>> modifiers;

    // Store selections as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "selections", columnDefinition = "jsonb")
    private List<Map<String, Object>> selections;

    // Store armor proficiencies as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "armor_proficiencies", columnDefinition = "jsonb")
    private List<String> armorProficiencies;

    // Store weapon proficiencies as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "weapon_proficiencies", columnDefinition = "jsonb")
    private List<String> weaponProficiencies;

    // Store saving throw proficiencies as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "saving_throw_proficiencies", columnDefinition = "jsonb")
    private List<String> savingThrowProficiencies;

    // Store skill options as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "skill_options", columnDefinition = "jsonb")
    private Map<String, Object> skillOptions;

    @Column(name = "homebrew")
    private Boolean homebrew;

    @Column(name = "source")
    private String source;

    @Column(name = "page")
    private Integer page;
}
