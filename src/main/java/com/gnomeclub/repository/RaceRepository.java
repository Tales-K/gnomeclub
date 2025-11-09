package com.gnomeclub.repository;

import com.gnomeclub.entity.Race;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RaceRepository extends JpaRepository<Race, Long> {
    Optional<Race> findByKey(String key);
    List<Race> findByPluginId(Long pluginId);
}
