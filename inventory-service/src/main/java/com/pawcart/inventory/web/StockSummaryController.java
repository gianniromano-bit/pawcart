package com.pawcart.inventory.web;

import com.pawcart.inventory.dto.StockSummary;
import com.pawcart.inventory.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
public class StockSummaryController {
    private final StockService service;

    /** lowOnly=true limits the calculation to lines that are LOW or OUT. */
    @GetMapping("/summary")
    StockSummary summary(@RequestParam(required = false) Long centreId,
                         @RequestParam(defaultValue = "false") boolean lowOnly) {
        return service.summary(centreId, lowOnly);
    }
}
