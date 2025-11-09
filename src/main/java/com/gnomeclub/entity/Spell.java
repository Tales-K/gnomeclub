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
@Table(name = "spells")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Spell {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "spell_key", nullable = false)
    private String key;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @JoinColumn(name = "plugin_id")
    private Plugin plugin;

    @Column(name = "level")
    private Integer level;

    @Column(name = "school")
    private String school;

    @Column(name = "casting_time")
    private String castingTime;

    @Column(name = "range_val")
    private String range;

    @Column(name = "components")
    private String components;

    @Column(name = "duration")
    private String duration;

    @Column(name = "concentration")
    private Boolean concentration;

    @Column(name = "ritual")
    private Boolean ritual;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "higher_level", columnDefinition = "TEXT")
    private String higherLevel;

    // Store spell lists (classes that can cast this) as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "spell_lists", columnDefinition = "jsonb")
    private List<String> spellLists;

    // Store modifiers as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "modifiers", columnDefinition = "jsonb")
    private List<Map<String, Object>> modifiers;

    @Column(name = "homebrew")
    private Boolean homebrew;

    @Column(name = "source")
    private String source;

    @Column(name = "page")
    private Integer page;
}
