package com.gnomeclub.repository;

import com.gnomeclub.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    Optional<Item> findByKey(String key);
    List<Item> findByPluginId(Long pluginId);
    List<Item> findByType(String type);
}
