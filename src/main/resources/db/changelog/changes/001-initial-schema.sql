-- Create plugins table
CREATE TABLE plugins (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    option_pack_key VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    original_filename VARCHAR(255),
    metadata JSONB,
    created_at TIMESTAMP NOT NULL
);

-- Create races table
CREATE TABLE races (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    race_key VARCHAR(255) NOT NULL,
    plugin_id BIGINT REFERENCES plugins(id),
    description TEXT,
    ability_bonuses JSONB,
    traits JSONB,
    modifiers JSONB,
    selections JSONB,
    speed INT,
    size VARCHAR(50),
    darkvision INT,
    languages JSONB,
    homebrew BOOLEAN,
    source VARCHAR(255),
    page INT
);

CREATE INDEX idx_race_key ON races(race_key);
CREATE INDEX idx_race_plugin ON races(plugin_id);

-- Create character_classes table
CREATE TABLE character_classes (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    class_key VARCHAR(255) NOT NULL,
    plugin_id BIGINT REFERENCES plugins(id),
    hit_die INT,
    spellcasting_ability VARCHAR(50),
    spell_list_key VARCHAR(255),
    level_features JSONB,
    modifiers JSONB,
    selections JSONB,
    armor_proficiencies JSONB,
    weapon_proficiencies JSONB,
    saving_throw_proficiencies JSONB,
    skill_options JSONB,
    homebrew BOOLEAN,
    source VARCHAR(255),
    page INT
);

CREATE INDEX idx_class_key ON character_classes(class_key);
CREATE INDEX idx_class_plugin ON character_classes(plugin_id);

-- Create spells table
CREATE TABLE spells (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    spell_key VARCHAR(255) NOT NULL,
    plugin_id BIGINT REFERENCES plugins(id),
    level INT,
    school VARCHAR(100),
    casting_time VARCHAR(100),
    range_val VARCHAR(100),
    components VARCHAR(100),
    duration VARCHAR(100),
    concentration BOOLEAN,
    ritual BOOLEAN,
    description TEXT,
    higher_level TEXT,
    spell_lists JSONB,
    modifiers JSONB,
    homebrew BOOLEAN,
    source VARCHAR(255),
    page INT
);

CREATE INDEX idx_spell_key ON spells(spell_key);
CREATE INDEX idx_spell_level ON spells(level);
CREATE INDEX idx_spell_plugin ON spells(plugin_id);

-- Create feats table
CREATE TABLE feats (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    feat_key VARCHAR(255) NOT NULL,
    plugin_id BIGINT REFERENCES plugins(id),
    description TEXT,
    prerequisites JSONB,
    modifiers JSONB,
    selections JSONB,
    homebrew BOOLEAN,
    source VARCHAR(255),
    page INT
);

CREATE INDEX idx_feat_key ON feats(feat_key);
CREATE INDEX idx_feat_plugin ON feats(plugin_id);

-- Create backgrounds table
CREATE TABLE backgrounds (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    background_key VARCHAR(255) NOT NULL,
    plugin_id BIGINT REFERENCES plugins(id),
    description TEXT,
    skill_proficiencies JSONB,
    tool_proficiencies JSONB,
    languages JSONB,
    equipment JSONB,
    feature_name VARCHAR(255),
    feature_description TEXT,
    modifiers JSONB,
    homebrew BOOLEAN,
    source VARCHAR(255),
    page INT
);

CREATE INDEX idx_background_key ON backgrounds(background_key);
CREATE INDEX idx_background_plugin ON backgrounds(plugin_id);

-- Create items table
CREATE TABLE items (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    item_key VARCHAR(255) NOT NULL,
    plugin_id BIGINT REFERENCES plugins(id),
    item_type VARCHAR(100),
    subtype VARCHAR(100),
    rarity VARCHAR(50),
    attunement BOOLEAN,
    description TEXT,
    weight DECIMAL(10,2),
    cost_value DECIMAL(10,2),
    cost_unit VARCHAR(20),
    properties JSONB,
    modifiers JSONB,
    homebrew BOOLEAN,
    source VARCHAR(255),
    page INT
);

CREATE INDEX idx_item_key ON items(item_key);
CREATE INDEX idx_item_type ON items(item_type);
CREATE INDEX idx_item_plugin ON items(plugin_id);

