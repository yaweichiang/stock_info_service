package com.yawei.stockinfoservice.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_stock")
@Getter
@Setter
@NoArgsConstructor
public class UserStock {

    @EmbeddedId
    private UserStockId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }

    public UserStock(User user, String stockCode) {
        this.user = user;
        this.id = new UserStockId(user.getId(), stockCode);
    }

    public String getStockCode() {
        return id.getStockCode();
    }
}
