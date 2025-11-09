package com.gnomeclub.repository;

import com.gnomeclub.entity.Feat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeatRepository extends JpaRepository<Feat, Long> {
    Optional<Feat> findByKey(String key);
    List<Feat> findByPluginId(Long pluginId);
}
