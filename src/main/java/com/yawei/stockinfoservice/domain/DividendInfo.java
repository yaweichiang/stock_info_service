package com.yawei.stockinfoservice.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "dividend_info",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_dividend_stock_exdate",
                columnNames = {"stock_code", "ex_dividend_date"}
        ))
@Getter
@Setter
@NoArgsConstructor
public class DividendInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stock_code", nullable = false, length = 10)
    private String stockCode;

    @Column(name = "stock_name", length = 100)
    private String stockName;

    @Column(name = "ex_dividend_date")
    private LocalDate exDividendDate;

    @Column(name = "cash_dividend", precision = 10, scale = 4)
    private BigDecimal cashDividend = BigDecimal.ZERO;

    @Column(name = "stock_dividend", precision = 10, scale = 4)
    private BigDecimal stockDividend = BigDecimal.ZERO;

    @Column(name = "payment_date")
    private LocalDate paymentDate;

    @Column(name = "source", length = 20, nullable = false)
    private String source = "TWSE";

    @Column(name = "fetched_at", nullable = false)
    private LocalDateTime fetchedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (fetchedAt == null) fetchedAt = LocalDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
