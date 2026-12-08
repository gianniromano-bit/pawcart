package com.pawcart.inventory.repository;

import com.pawcart.inventory.model.StockLevel;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockLevelRepository extends JpaRepository<StockLevel, Long> {
    Optional<StockLevel> findByItemIdAndCentreId(Long itemId, Long centreId);
    List<StockLevel> findByCentreId(Long centreId);
    boolean existsByCentreId(Long centreId);
    void deleteByItemId(Long itemId);
}
