package com.yawei.stockinfoservice.controller;

import com.yawei.stockinfoservice.domain.DividendInfo;
import com.yawei.stockinfoservice.dto.DividendCheckResult;
import com.yawei.stockinfoservice.repository.DividendInfoRepository;
import com.yawei.stockinfoservice.service.DividendNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/dividend")
@RequiredArgsConstructor
public class DividendController {

    private final DividendNotificationService dividendNotificationService;
    private final DividendInfoRepository dividendInfoRepository;

    /**
     * Jenkins calls this endpoint on schedule to trigger dividend check + notifications.
     */
    @PostMapping("/check")
    public ResponseEntity<DividendCheckResult> check() {
        log.info("Dividend check triggered");
        DividendCheckResult result = dividendNotificationService.checkAndNotify();
        log.info("Dividend check completed: {}", result);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/info/{stockCode}")
    public ResponseEntity<List<DividendInfo>> getDividendInfo(@PathVariable String stockCode) {
        List<DividendInfo> info = dividendInfoRepository
                .findByStockCodeOrderByExDividendDateDesc(stockCode.toUpperCase());
        return ResponseEntity.ok(info);
    }
}
