package com.yawei.stockinfoservice.repository;

import com.yawei.stockinfoservice.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByLineUserId(String lineUserId);

    boolean existsByLineUserId(String lineUserId);
}
