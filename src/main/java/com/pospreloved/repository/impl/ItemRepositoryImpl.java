package com.pospreloved.repository.impl;

import com.pospreloved.entity.Category;
import com.pospreloved.entity.Item;
import com.pospreloved.entity.ItemStatus;
import com.pospreloved.repository.ItemRepository;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Repository
public class ItemRepositoryImpl implements ItemRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Item> findAll() {
        return em.createQuery("SELECT i FROM Item i ORDER BY i.id DESC", Item.class)
                .getResultList();
    }

    @Override
    public Optional<Item> findById(Long id) {
        return Optional.ofNullable(em.find(Item.class, id));
    }

    @Override
    public List<Item> findByNameLike(String keyword) {
        return em.createQuery("SELECT i FROM Item i WHERE LOWER(i.name) LIKE :kw ORDER BY i.name", Item.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getResultList();
    }

    @Override
    public List<Item> findByCategory(Category category) {
        return em.createQuery("SELECT i FROM Item i WHERE i.category = :c ORDER BY i.name", Item.class)
                .setParameter("c", category)
                .getResultList();
    }

    @Override
    public List<Item> findByStatus(ItemStatus status) {
        return em.createQuery("SELECT i FROM Item i WHERE i.status = :s ORDER BY i.name", Item.class)
                .setParameter("s", status)
                .getResultList();
    }

    @Override
    public Item save(Item item) {
        if (item.getId() == null) {
            em.persist(item);
            return item;
        } else {
            return em.merge(item);
        }
    }

    @Override
    public void deleteById(Long id) {
        Item managed = em.find(Item.class, id);
        if (managed != null) em.remove(managed);
    }
}
