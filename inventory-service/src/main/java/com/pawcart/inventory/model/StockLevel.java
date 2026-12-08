package com.pawcart.inventory.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"item_id", "centre_id"}))
@Getter @Setter
public class StockLevel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_id", nullable = false)
    private Long itemId;

    private String sku;
    private String itemName;

    @ManyToOne(optional = false)
    @JoinColumn(name = "centre_id")
    private Centre centre;

    private int quantity;
    private int reorderLevel;

    @UpdateTimestamp
    private LocalDateTime lastUpdated;
}
