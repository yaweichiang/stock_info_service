package com.yawei.stockinfoservice.service;

import com.yawei.stockinfoservice.domain.DividendInfo;
import com.yawei.stockinfoservice.dto.TwseDividendItem;
import com.yawei.stockinfoservice.repository.DividendInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DividendFetchService {

    private static final DateTimeFormatter SLASH_DATE = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private static final DateTimeFormatter COMPACT_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final DividendInfoRepository dividendInfoRepository;
    private final RestClient restClient = RestClient.create();

    @Value("${twse.api.base-url}")
    private String twseBaseUrl;

    @Value("${twse.api.dividend-endpoint}")
    private String twseDividendEndpoint;

    /**
     * Fetches dividend announcements from TWSE Open API and upserts them into the database.
     *
     * @return number of records upserted
     */
    @Transactional
    public int fetchAndSave() {
        List<TwseDividendItem> items = fetchFromTwse();
        log.info("Fetched {} dividend records from TWSE", items.size());

        int upserted = 0;
        for (TwseDividendItem item : items) {
            try {
                upserted += upsert(item, "TWSE");
            } catch (Exception e) {
                log.warn("Failed to upsert dividend for stock {}: {}", item.getStockCode(), e.getMessage());
            }
        }
        return upserted;
    }

    private List<TwseDividendItem> fetchFromTwse() {
        String url = twseBaseUrl + twseDividendEndpoint;
        log.debug("Fetching TWSE dividend data from {}", url);

        try {
            List<TwseDividendItem> result = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            return result != null ? result : List.of();
        } catch (Exception e) {
            log.error("Failed to fetch dividend data from TWSE: {}", e.getMessage());
            return List.of();
        }
    }

    private int upsert(TwseDividendItem item, String source) {
        LocalDate exDate = parseDate(item.getCashExDividendDate());
        if (item.getStockCode() == null || exDate == null) return 0;

        BigDecimal cashDiv = parseBigDecimal(item.getCashEarningDividend())
                .add(parseBigDecimal(item.getCashStatutoryReserveDividend()));
        BigDecimal stockDiv = parseBigDecimal(item.getStockEarningDividend())
                .add(parseBigDecimal(item.getStockStatutoryReserveDividend()));

        DividendInfo info = dividendInfoRepository
                .findByStockCodeAndExDividendDate(item.getStockCode(), exDate)
                .orElseGet(DividendInfo::new);

        info.setStockCode(item.getStockCode());
        info.setStockName(item.getStockName());
        info.setExDividendDate(exDate);
        info.setCashDividend(cashDiv);
        info.setStockDividend(stockDiv);
        info.setPaymentDate(parseDate(item.getCashDividendPayableDate()));
        info.setSource(source);
        info.setFetchedAt(LocalDateTime.now());

        dividendInfoRepository.save(info);
        return 1;
    }

    private LocalDate parseDate(String raw) {
        if (raw == null || raw.isBlank() || raw.equals("--")) return null;
        String trimmed = raw.trim();
        try {
            return trimmed.contains("/")
                    ? LocalDate.parse(trimmed, SLASH_DATE)
                    : LocalDate.parse(trimmed, COMPACT_DATE);
        } catch (DateTimeParseException e) {
            log.debug("Unparseable date '{}': {}", trimmed, e.getMessage());
            return null;
        }
    }

    private BigDecimal parseBigDecimal(String raw) {
        if (raw == null || raw.isBlank() || raw.equals("--")) return BigDecimal.ZERO;
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
