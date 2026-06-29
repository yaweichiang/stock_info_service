package com.yawei.stockinfoservice.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class UserStockId implements Serializable {

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "stock_code", length = 10)
    private String stockCode;
}
