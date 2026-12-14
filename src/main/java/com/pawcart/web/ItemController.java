package com.pawcart.web;

import com.pawcart.inventory.InventoryClient;
import com.pawcart.model.*;
import com.pawcart.repository.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.client.RestClientException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {
    private final ItemRepository items;
    private final BrandRepository brands;
    private final CategoryRepository categories;
    private final InventoryClient inventory;

    private void options(Model m) {
        m.addAttribute("brands", brands.findAll());
        m.addAttribute("categories", categories.findAll());
        m.addAttribute("petTypes", PetType.values());
    }

    @GetMapping("/new")
    String form(Model m) {
        m.addAttribute("itemForm", new ItemForm());
        options(m);
        return "items/form";
    }

    @PostMapping
    String save(@Valid @ModelAttribute("itemForm") ItemForm f, BindingResult br, Model m,
                RedirectAttributes ra) {
        Brand brand = f.getBrandId() == null ? null : brands.findById(f.getBrandId()).orElse(null);
        Category cat = f.getCategoryId() == null ? null : categories.findById(f.getCategoryId()).orElse(null);
        if (f.getBrandId() != null && brand == null) br.rejectValue("brandId", "invalid", "Unknown brand");
        if (f.getCategoryId() != null && cat == null) br.rejectValue("categoryId", "invalid", "Unknown category");
        if (br.hasErrors()) {
            options(m);
            return "items/form";
        }
        Item i = new Item();
        i.setName(f.getName());
        i.setDescription(f.getDescription());
        i.setSku(f.getSku());
        i.setPrice(f.getPrice());
        i.setPetType(f.getPetType());
        i.setImageUrl(f.getImageUrl());
        i.setBrand(brand);
        i.setCategory(cat);
        Item saved = items.save(i);
        ra.addFlashAttribute("message", "Item saved.");
        // Create the starting stock line in the Inventory service. If it is down the item is
        // still saved; we just warn (RestClientException covers timeouts, refused and 4xx/5xx).
        try {
            inventory.createStock(saved);
        } catch (RestClientException e) {
            ra.addFlashAttribute("warning", "The item was saved, but its stock line was not created: "
                    + InventoryClient.describe(e) + ".");
        }
        return "redirect:/items/" + saved.getId();
    }

    @GetMapping("/{id}")
    String detail(@PathVariable Long id, Model m) {
        m.addAttribute("item", items.findById(id).orElseThrow());
        return "items/detail";
    }
}
