package com.pospreloved.service.impl;

import com.pospreloved.entity.Category;
import com.pospreloved.entity.Item;
import com.pospreloved.entity.ItemStatus;
import com.pospreloved.repository.ItemRepository;
import com.pospreloved.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;

    @Autowired
    public ItemServiceImpl(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Item> findAll() {
        return itemRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Item> findAvailable() {
        return itemRepository.findByStatus(ItemStatus.AVAILABLE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Item> searchByName(String keyword) {
        return itemRepository.findByNameLike(keyword == null ? "" : keyword);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Item> findByCategory(Category category) {
        return itemRepository.findByCategory(category);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Item> findById(Long id) {
        return itemRepository.findById(id);
    }

    @Override
    @Transactional
    public Item save(Item item) {
        return itemRepository.save(item);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        itemRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void markSold(Long id) {
        itemRepository.findById(id).ifPresent(i -> {
            i.setStatus(ItemStatus.SOLD);
            itemRepository.save(i);
        });
    }
}
