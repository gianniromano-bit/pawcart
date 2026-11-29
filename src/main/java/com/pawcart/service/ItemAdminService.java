package com.pawcart.service;

import com.pawcart.model.Item;
import com.pawcart.repository.InventoryRepository;
import com.pawcart.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ItemAdminService {
    private final ItemRepository items;
    private final InventoryRepository inventory;

    /**
     * Deletes an item together with its stock rows (inventory has a foreign key to item,
     * so deleting the item alone would fail). Returns the deleted item's name for the flash message.
     */
    @Transactional
    public String delete(Long id) {
        Item item = items.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
        inventory.deleteByItemId(id);
        items.delete(item);
        return item.getName();
    }
}
