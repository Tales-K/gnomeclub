package com.gnomeclub.entity;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * JPA Entity representing an orcbrew plugin file.
 * 
 * <p>A Plugin represents a collection of D&D 5e content from a single .orcbrew file.
 * It stores metadata about the plugin and serves as a parent entity for all content
 * (races, classes, spells, etc.) parsed from that file.</p>
 * 
 * @author GnomeClub
 * @since 1.0
 */
@Entity
@Table(name = "plugins")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Plugin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "option_pack_key", unique = true, nullable = false)
    private String optionPackKey;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "original_filename")
    private String originalFilename;

    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Cascade delete all related entities when plugin is deleted
    @OneToMany(mappedBy = "plugin", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Race> races = new ArrayList<>();

    @OneToMany(mappedBy = "plugin", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CharacterClass> classes = new ArrayList<>();

    @OneToMany(mappedBy = "plugin", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Spell> spells = new ArrayList<>();

    @OneToMany(mappedBy = "plugin", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Feat> feats = new ArrayList<>();

    @OneToMany(mappedBy = "plugin", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Background> backgrounds = new ArrayList<>();

    @OneToMany(mappedBy = "plugin", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Item> items = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
