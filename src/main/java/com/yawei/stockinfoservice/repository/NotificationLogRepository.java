package com.yawei.stockinfoservice.repository;

import com.yawei.stockinfoservice.domain.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {

    boolean existsByUserIdAndStockCodeAndExDividendDateAndChannel(
            Long userId, String stockCode, LocalDate exDividendDate, String channel);
}
