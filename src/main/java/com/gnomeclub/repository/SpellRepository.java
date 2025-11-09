package com.gnomeclub.repository;

import com.gnomeclub.entity.Spell;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpellRepository extends JpaRepository<Spell, Long> {
    Optional<Spell> findByKey(String key);
    List<Spell> findByPluginId(Long pluginId);
    List<Spell> findByLevel(Integer level);
}
