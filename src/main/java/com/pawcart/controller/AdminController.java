package com.pawcart.controller;

import com.pawcart.repository.BrandRepository;
import com.pawcart.repository.CustomerRepository;
import com.pawcart.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Admin area. Everything under /admin/** is ADMIN-only (see SecurityConfig). */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private static final int PAGE_SIZE = 10;

    private final ItemRepository items;
    private final BrandRepository brands;
    private final CustomerRepository customers;

    @GetMapping
    String dashboard(Model m) {
        m.addAttribute("itemCount", items.count());
        m.addAttribute("brandCount", brands.count());
        m.addAttribute("accountCount", customers.count());
        return "admin/dashboard";
    }

    @GetMapping("/items")
    String manageItems(@RequestParam(defaultValue = "0") int page, Model m) {
        m.addAttribute("items",
                items.findAll(PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("name"))));
        return "admin/items";
    }
}
