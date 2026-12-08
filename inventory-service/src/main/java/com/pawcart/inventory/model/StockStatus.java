package com.pawcart.inventory.model;

public enum StockStatus {
    OK, LOW, OUT;

    /** OUT at zero, LOW at or below the reorder level, otherwise OK. */
    public static StockStatus of(int quantity, int reorderLevel) {
        if (quantity <= 0) return OUT;
        return quantity <= reorderLevel ? LOW : OK;
    }

    public static StockStatus of(StockLevel s) {
        return of(s.getQuantity(), s.getReorderLevel());
    }
}
