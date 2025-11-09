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
@Table(name = "items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "item_key", nullable = false)
    private String key;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @JoinColumn(name = "plugin_id")
    private Plugin plugin;

    @Column(name = "type")
    private String type;

    @Column(name = "subtype")
    private String subtype;

    @Column(name = "rarity")
    private String rarity;

    @Column(name = "attunement")
    private Boolean attunement;

    @Column(name = "cost_value")
    private Double costValue;

    @Column(name = "cost_unit")
    private String costUnit;

    @Column(name = "weight")
    private Double weight;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Store weapon properties as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "weapon_properties", columnDefinition = "jsonb")
    private Map<String, Object> weaponProperties;

    // Store armor properties as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "armor_properties", columnDefinition = "jsonb")
    private Map<String, Object> armorProperties;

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
