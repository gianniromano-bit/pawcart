package com.pawcart.inventory.web;

import com.pawcart.inventory.dto.AdjustRequest;
import com.pawcart.inventory.dto.StockLevelRequest;
import com.pawcart.inventory.dto.StockLevelResponse;
import com.pawcart.inventory.model.StockLevel;
import com.pawcart.inventory.model.StockStatus;
import com.pawcart.inventory.service.StockService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock-levels")
@RequiredArgsConstructor
public class StockLevelController {
    private final StockService service;

    @GetMapping
    List<StockLevelResponse> list(@RequestParam(required = false) Long centreId,
                                  @RequestParam(required = false) Long itemId,
                                  @RequestParam(required = false) StockStatus status) {
        return service.list(centreId, itemId, status);
    }

    @GetMapping("/{id}")
    StockLevelResponse get(@PathVariable Long id) {
        return StockLevelResponse.from(service.get(id));
    }

    @PostMapping
    ResponseEntity<StockLevelResponse> create(@Valid @RequestBody StockLevelRequest request) {
        StockLevel created = service.create(request);
        return ResponseEntity.created(URI.create("/api/stock-levels/" + created.getId()))
                .body(StockLevelResponse.from(created));
    }

    @PutMapping("/{id}")
    StockLevelResponse update(@PathVariable Long id, @Valid @RequestBody StockLevelRequest request) {
        return StockLevelResponse.from(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-item/{itemId}")
    ResponseEntity<Void> deleteByItem(@PathVariable Long itemId) {
        service.deleteByItem(itemId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/adjust")
    StockLevelResponse adjust(@PathVariable Long id, @Valid @RequestBody AdjustRequest request) {
        return StockLevelResponse.from(service.adjust(id, request.delta()));
    }
}
