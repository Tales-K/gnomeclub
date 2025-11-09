package com.gnomeclub.repository;

import com.gnomeclub.entity.CharacterClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharacterClassRepository extends JpaRepository<CharacterClass, Long> {
    Optional<CharacterClass> findByKey(String key);
    List<CharacterClass> findByPluginId(Long pluginId);
}
