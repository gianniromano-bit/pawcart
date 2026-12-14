package com.pawcart.controller;

import com.pawcart.inventory.InventoryClient;
import com.pawcart.model.Brand;
import com.pawcart.model.Category;
import com.pawcart.model.Item;
import com.pawcart.model.PetType;
import com.pawcart.repository.BrandRepository;
import com.pawcart.repository.CategoryRepository;
import com.pawcart.repository.ItemRepository;
import com.pawcart.service.ItemAdminService;
import com.pawcart.web.ItemForm;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Edit and delete for items (Deliverable 2). Access is enforced in SecurityConfig:
 *  - /items/{id}/edit          ADMIN and STAFF (GET shows the form, POST saves it)
 *  - POST /items/{id}/delete   ADMIN only
 * Kept separate from ItemController (add/save/detail) to avoid merge conflicts.
 */
@Controller
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemEditController {

    private final ItemRepository items;
    private final BrandRepository brands;
    private final CategoryRepository categories;
    private final ItemAdminService adminService;
    private final InventoryClient inventory;

    private void options(Model m) {
        m.addAttribute("brands", brands.findAll());
        m.addAttribute("categories", categories.findAll());
        m.addAttribute("petTypes", PetType.values());
    }

    private Item find(Long id) {
        return items.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
    }

    @GetMapping("/{id}/edit")
    String editForm(@PathVariable Long id, Model m) {
        Item i = find(id);
        ItemForm f = new ItemForm();
        f.setName(i.getName());
        f.setDescription(i.getDescription());
        f.setSku(i.getSku());
        f.setPrice(i.getPrice());
        f.setPetType(i.getPetType());
        f.setImageUrl(i.getImageUrl());
        f.setBrandId(i.getBrand() == null ? null : i.getBrand().getId());
        f.setCategoryId(i.getCategory() == null ? null : i.getCategory().getId());
        m.addAttribute("itemForm", f);
        m.addAttribute("itemId", id); // switches items/form.html into edit mode
        options(m);
        return "items/form";
    }

    @PostMapping("/{id}/edit")
    String update(@PathVariable Long id,
                  @Valid @ModelAttribute("itemForm") ItemForm f,
                  BindingResult br,
                  Model m,
                  RedirectAttributes ra) {
        Item i = find(id);
        Brand brand = f.getBrandId() == null ? null : brands.findById(f.getBrandId()).orElse(null);
        Category cat = f.getCategoryId() == null ? null : categories.findById(f.getCategoryId()).orElse(null);
        if (f.getBrandId() != null && brand == null) br.rejectValue("brandId", "invalid", "Unknown brand");
        if (f.getCategoryId() != null && cat == null) br.rejectValue("categoryId", "invalid", "Unknown category");
        if (br.hasErrors()) {
            m.addAttribute("itemId", id);
            options(m);
            return "items/form";
        }
        i.setName(f.getName());
        i.setDescription(f.getDescription());
        i.setSku(f.getSku());
        i.setPrice(f.getPrice());
        i.setPetType(f.getPetType());
        i.setImageUrl(f.getImageUrl());
        i.setBrand(brand);
        i.setCategory(cat);
        items.save(i);
        ra.addFlashAttribute("message", "Item updated.");
        return "redirect:/items/" + id;
    }

    @PostMapping("/{id}/delete")
    String delete(@PathVariable Long id, RedirectAttributes ra) {
        String name = adminService.delete(id); // local delete is committed before we call the service
        ra.addFlashAttribute("message", "Deleted \"" + name + "\".");
        try {
            inventory.deleteStockForItem(id);
        } catch (RestClientException e) {
            ra.addFlashAttribute("warning", "The item was deleted, but its stock lines were not removed from "
                    + "the Inventory service (" + InventoryClient.describe(e) + "). Stock for item " + id
                    + " may still be listed there.");
        }
        return "redirect:/admin/items";
    }
}
