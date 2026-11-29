package com.pawcart.repository;

import com.pawcart.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    /** Used when an item is deleted: stock rows reference the item, so they go first. */
    void deleteByItemId(Long itemId);
}
