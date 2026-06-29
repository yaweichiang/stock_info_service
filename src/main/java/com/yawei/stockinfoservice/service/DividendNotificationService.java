package com.yawei.stockinfoservice.service;

import com.yawei.stockinfoservice.domain.DividendInfo;
import com.yawei.stockinfoservice.domain.NotificationLog;
import com.yawei.stockinfoservice.domain.User;
import com.yawei.stockinfoservice.domain.UserStock;
import com.yawei.stockinfoservice.dto.DividendCheckResult;
import com.yawei.stockinfoservice.notification.NotificationChannel;
import com.yawei.stockinfoservice.repository.DividendInfoRepository;
import com.yawei.stockinfoservice.repository.NotificationLogRepository;
import com.yawei.stockinfoservice.repository.UserStockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DividendNotificationService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private static final int ADVANCE_NOTICE_DAYS = 7;

    private final DividendFetchService dividendFetchService;
    private final DividendInfoRepository dividendInfoRepository;
    private final UserStockRepository userStockRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final List<NotificationChannel> notificationChannels;

    /**
     * Entry point called by POST /api/dividend/check (Jenkins trigger).
     * 1. Fetch latest dividend data from TWSE
     * 2. Find upcoming ex-dividend events within the notice window
     * 3. Notify each user watching affected stocks (deduped by notification_log)
     */
    @Transactional
    public DividendCheckResult checkAndNotify() {
        int fetched = dividendFetchService.fetchAndSave();

        LocalDate today = LocalDate.now();
        LocalDate horizon = today.plusDays(ADVANCE_NOTICE_DAYS);

        List<DividendInfo> upcoming = dividendInfoRepository.findByExDividendDateBetween(today, horizon);
        log.info("Found {} upcoming dividend events between {} and {}", upcoming.size(), today, horizon);

        int sent = 0;
        int skipped = 0;

        for (DividendInfo dividend : upcoming) {
            List<UserStock> watchers = userStockRepository.findByStockCodeWithUser(dividend.getStockCode());

            for (UserStock watcher : watchers) {
                User user = watcher.getUser();

                for (NotificationChannel channel : notificationChannels) {
                    if (alreadyNotified(user.getId(), dividend.getStockCode(),
                            dividend.getExDividendDate(), channel.channelName())) {
                        skipped++;
                        continue;
                    }

                    try {
                        String message = buildMessage(dividend);
                        channel.send(user.getLineUserId(), message);
                        recordLog(user, dividend, channel.channelName());
                        sent++;
                    } catch (Exception e) {
                        log.error("Notification failed for user {} stock {}: {}",
                                user.getId(), dividend.getStockCode(), e.getMessage());
                    }
                }
            }
        }

        return DividendCheckResult.builder()
                .stocksFetched(fetched)
                .dividendsUpserted(fetched)
                .notificationsSent(sent)
                .notificationsSkipped(skipped)
                .message("Completed")
                .build();
    }

    private boolean alreadyNotified(Long userId, String stockCode, LocalDate exDate, String channel) {
        return notificationLogRepository.existsByUserIdAndStockCodeAndExDividendDateAndChannel(
                userId, stockCode, exDate, channel);
    }

    private void recordLog(User user, DividendInfo dividend, String channelName) {
        NotificationLog log = new NotificationLog(
                user, dividend.getStockCode(), dividend.getExDividendDate(), channelName);
        notificationLogRepository.save(log);
    }

    private String buildMessage(DividendInfo d) {
        return String.format(
                """
                【股利通知】%s (%s)
                除息日：%s
                現金股利：%.4f 元/股
                股票股利：%.4f 股/千股
                發放日期：%s
                """,
                d.getStockName() != null ? d.getStockName() : "",
                d.getStockCode(),
                d.getExDividendDate() != null ? d.getExDividendDate().format(DATE_FMT) : "--",
                d.getCashDividend(),
                d.getStockDividend(),
                d.getPaymentDate() != null ? d.getPaymentDate().format(DATE_FMT) : "--"
        );
    }
}
