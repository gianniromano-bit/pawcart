package com.pawcart.inventory.service;

import com.pawcart.inventory.dto.*;
import com.pawcart.inventory.exception.ConflictException;
import com.pawcart.inventory.exception.NotFoundException;
import com.pawcart.inventory.model.Centre;
import com.pawcart.inventory.model.StockLevel;
import com.pawcart.inventory.model.StockStatus;
import com.pawcart.inventory.repository.CentreRepository;
import com.pawcart.inventory.repository.StockLevelRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StockService {
    private final StockLevelRepository stock;
    private final CentreRepository centres;

    // ---------- stock levels ----------

    public List<StockLevelResponse> list(Long centreId, Long itemId, StockStatus status) {
        return stock.findAll(Sort.by("id")).stream()
                .filter(s -> centreId == null || s.getCentre().getId().equals(centreId))
                .filter(s -> itemId == null || s.getItemId().equals(itemId))
                .filter(s -> status == null || StockStatus.of(s) == status)
                .map(StockLevelResponse::from)
                .toList();
    }

    public StockLevel get(Long id) {
        return stock.findById(id)
                .orElseThrow(() -> new NotFoundException("Stock level " + id + " not found"));
    }

    @Transactional
    public StockLevel create(StockLevelRequest r) {
        Centre c = centre(r.centreId());
        if (stock.findByItemIdAndCentreId(r.itemId(), c.getId()).isPresent()) {
            throw new ConflictException("Stock for item " + r.itemId() + " already exists at centre " + c.getId());
        }
        StockLevel s = new StockLevel();
        apply(s, r, c);
        return stock.save(s);
    }

    @Transactional
    public StockLevel update(Long id, StockLevelRequest r) {
        StockLevel s = get(id);
        Centre c = centre(r.centreId());
        stock.findByItemIdAndCentreId(r.itemId(), c.getId())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ConflictException("Stock for item " + r.itemId() + " already exists at centre " + c.getId());
                });
        apply(s, r, c);
        return stock.save(s);
    }

    @Transactional
    public void delete(Long id) {
        stock.delete(get(id));
    }

    @Transactional
    public void deleteByItem(Long itemId) {
        stock.deleteByItemId(itemId);
    }

    /** Domain logic: add or remove units, never going below zero. */
    @Transactional
    public StockLevel adjust(Long id, int delta) {
        StockLevel s = get(id);
        int updated = s.getQuantity() + delta;
        if (updated < 0) {
            throw new ConflictException("Adjustment would make quantity negative (current " + s.getQuantity() + ")");
        }
        s.setQuantity(updated);
        return stock.save(s);
    }

    // ---------- summary (custom endpoint) ----------

    public StockSummary summary(Long centreId, boolean lowOnly) {
        if (centreId != null) centre(centreId);

        List<StockLevel> lines = (centreId == null ? stock.findAll() : stock.findByCentreId(centreId)).stream()
                .filter(s -> !lowOnly || StockStatus.of(s) != StockStatus.OK)
                .toList();

        List<CentreSummary> byCentre = lines.stream()
                .collect(Collectors.groupingBy(s -> s.getCentre().getId()))
                .values().stream()
                .map(group -> {
                    Centre c = group.get(0).getCentre();
                    return new CentreSummary(c.getId(), c.getName(), group.size(),
                            group.stream().mapToInt(StockLevel::getQuantity).sum(),
                            count(group, StockStatus.LOW), count(group, StockStatus.OUT));
                })
                .sorted(Comparator.comparing(CentreSummary::centreName))
                .toList();

        List<StockLevelResponse> needReorder = lines.stream()
                .filter(s -> StockStatus.of(s) != StockStatus.OK)
                .map(StockLevelResponse::from)
                .toList();

        return new StockSummary(LocalDateTime.now(),
                lines.stream().mapToInt(StockLevel::getQuantity).sum(), lines.size(),
                count(lines, StockStatus.LOW), count(lines, StockStatus.OUT),
                byCentre, needReorder);
    }

    private int count(List<StockLevel> list, StockStatus status) {
        return (int) list.stream().filter(s -> StockStatus.of(s) == status).count();
    }

    // ---------- centres ----------

    public List<Centre> centres() {
        return centres.findAll(Sort.by("name"));
    }

    public Centre centre(Long id) {
        return centres.findById(id)
                .orElseThrow(() -> new NotFoundException("Centre " + id + " not found"));
    }

    @Transactional
    public Centre createCentre(CentreRequest r) {
        Centre c = new Centre();
        applyCentre(c, r);
        return centres.save(c);
    }

    @Transactional
    public Centre updateCentre(Long id, CentreRequest r) {
        Centre c = centre(id);
        applyCentre(c, r);
        return centres.save(c);
    }

    @Transactional
    public void deleteCentre(Long id) {
        Centre c = centre(id);
        if (stock.existsByCentreId(id)) {
            throw new ConflictException("Centre " + id + " still has stock levels");
        }
        centres.delete(c);
    }

    // ---------- helpers ----------

    private void apply(StockLevel s, StockLevelRequest r, Centre c) {
        s.setItemId(r.itemId());
        s.setSku(r.sku());
        s.setItemName(r.itemName());
        s.setCentre(c);
        s.setQuantity(r.quantity());
        s.setReorderLevel(r.reorderLevel());
    }

    private void applyCentre(Centre c, CentreRequest r) {
        c.setName(r.name());
        c.setCity(r.city());
        c.setProvince(r.province());
    }
}
