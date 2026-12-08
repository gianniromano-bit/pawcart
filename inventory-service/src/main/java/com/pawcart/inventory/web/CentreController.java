package com.pawcart.inventory.web;

import com.pawcart.inventory.dto.CentreRequest;
import com.pawcart.inventory.model.Centre;
import com.pawcart.inventory.service.StockService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/centres")
@RequiredArgsConstructor
public class CentreController {
    private final StockService service;

    @GetMapping
    List<Centre> list() {
        return service.centres();
    }

    @GetMapping("/{id}")
    Centre get(@PathVariable Long id) {
        return service.centre(id);
    }

    @PostMapping
    ResponseEntity<Centre> create(@Valid @RequestBody CentreRequest request) {
        Centre created = service.createCentre(request);
        return ResponseEntity.created(URI.create("/api/centres/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    Centre update(@PathVariable Long id, @Valid @RequestBody CentreRequest request) {
        return service.updateCentre(id, request);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteCentre(id);
        return ResponseEntity.noContent().build();
    }
}
