package com.yawei.stockinfoservice.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification_log",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_notification",
                columnNames = {"user_id", "stock_code", "ex_dividend_date", "channel"}
        ))
@Getter
@Setter
@NoArgsConstructor
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "stock_code", nullable = false, length = 10)
    private String stockCode;

    @Column(name = "ex_dividend_date", nullable = false)
    private LocalDate exDividendDate;

    @Column(name = "channel", nullable = false, length = 20)
    private String channel = "LINE";

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;

    @PrePersist
    void prePersist() {
        sentAt = LocalDateTime.now();
    }

    public NotificationLog(User user, String stockCode, LocalDate exDividendDate, String channel) {
        this.user = user;
        this.stockCode = stockCode;
        this.exDividendDate = exDividendDate;
        this.channel = channel;
    }
}
