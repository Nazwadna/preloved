package com.pospreloved.service;

import com.pospreloved.entity.Category;
import com.pospreloved.entity.Item;

import java.util.List;
import java.util.Optional;

public interface ItemService {
    List<Item> findAll();
    List<Item> findAvailable();
    List<Item> searchByName(String keyword);
    List<Item> findByCategory(Category category);
    Optional<Item> findById(Long id);
    Item save(Item item);
    void deleteById(Long id);
    void markSold(Long id);
}
