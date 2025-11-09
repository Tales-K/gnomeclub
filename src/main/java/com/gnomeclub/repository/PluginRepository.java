package com.gnomeclub.repository;

import com.gnomeclub.entity.Plugin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PluginRepository extends JpaRepository<Plugin, Long> {
    Optional<Plugin> findByOptionPackKey(String optionPackKey);
    boolean existsByOptionPackKey(String optionPackKey);
}
