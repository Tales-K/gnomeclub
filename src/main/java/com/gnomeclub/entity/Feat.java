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
@Table(name = "feats")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Feat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "feat_key", nullable = false)
    private String key;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @JoinColumn(name = "plugin_id")
    private Plugin plugin;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Store prerequisites as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "prerequisites", columnDefinition = "jsonb")
    private Map<String, Object> prerequisites;

    // Store modifiers as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "modifiers", columnDefinition = "jsonb")
    private List<Map<String, Object>> modifiers;

    // Store selections as JSONB
    @Type(JsonBinaryType.class)
    @Column(name = "selections", columnDefinition = "jsonb")
    private List<Map<String, Object>> selections;

    @Column(name = "homebrew")
    private Boolean homebrew;

    @Column(name = "source")
    private String source;

    @Column(name = "page")
    private Integer page;
}
