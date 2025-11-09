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
@Table(name = "backgrounds")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Background {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "background_key", nullable = false)
    private String key;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @JoinColumn(name = "plugin_id")
    private Plugin plugin;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Store skill proficiencies as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "skill_proficiencies", columnDefinition = "jsonb")
    private List<String> skillProficiencies;

    // Store tool proficiencies as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "tool_proficiencies", columnDefinition = "jsonb")
    private List<String> toolProficiencies;

    // Store languages as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "languages", columnDefinition = "jsonb")
    private List<String> languages;

    // Store equipment as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "equipment", columnDefinition = "jsonb")
    private List<Map<String, Object>> equipment;

    @Column(name = "feature_name")
    private String featureName;

    @Column(name = "feature_description", columnDefinition = "TEXT")
    private String featureDescription;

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
