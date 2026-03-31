package com.pospreloved.repository;

import com.pospreloved.entity.Category;
import com.pospreloved.entity.Item;
import com.pospreloved.entity.ItemStatus;

import java.util.List;
import java.util.Optional;

public interface ItemRepository {
    List<Item> findAll();
    Optional<Item> findById(Long id);
    List<Item> findByNameLike(String keyword);
    List<Item> findByCategory(Category category);
    List<Item> findByStatus(ItemStatus status);
    Item save(Item item);
    void deleteById(Long id);
}
