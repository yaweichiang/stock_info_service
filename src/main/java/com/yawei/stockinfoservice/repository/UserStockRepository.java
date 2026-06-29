package com.yawei.stockinfoservice.repository;

import com.yawei.stockinfoservice.domain.UserStock;
import com.yawei.stockinfoservice.domain.UserStockId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UserStockRepository extends JpaRepository<UserStock, UserStockId> {

    List<UserStock> findByIdUserId(Long userId);

    // Find all users watching a specific stock (with their user data eagerly loaded)
    @Query("SELECT us FROM UserStock us JOIN FETCH us.user WHERE us.id.stockCode = :stockCode")
    List<UserStock> findByStockCodeWithUser(String stockCode);

    // Find distinct stock codes being watched by at least one user
    @Query("SELECT DISTINCT us.id.stockCode FROM UserStock us")
    List<String> findAllDistinctStockCodes();
}
