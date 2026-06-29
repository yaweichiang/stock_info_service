package com.yawei.stockinfoservice.repository;

import com.yawei.stockinfoservice.domain.DividendInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DividendInfoRepository extends JpaRepository<DividendInfo, Long> {

    Optional<DividendInfo> findByStockCodeAndExDividendDate(String stockCode, LocalDate exDividendDate);

    List<DividendInfo> findByStockCodeOrderByExDividendDateDesc(String stockCode);

    // Find dividends with ex-dividend date in the next N days (for advance notifications)
    List<DividendInfo> findByExDividendDateBetween(LocalDate from, LocalDate to);
}
