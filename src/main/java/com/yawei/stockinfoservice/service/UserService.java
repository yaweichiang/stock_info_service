package com.yawei.stockinfoservice.service;

import com.yawei.stockinfoservice.domain.User;
import com.yawei.stockinfoservice.domain.UserStock;
import com.yawei.stockinfoservice.domain.UserStockId;
import com.yawei.stockinfoservice.dto.UserRequest;
import com.yawei.stockinfoservice.dto.UserResponse;
import com.yawei.stockinfoservice.exception.ConflictException;
import com.yawei.stockinfoservice.exception.ResourceNotFoundException;
import com.yawei.stockinfoservice.repository.UserRepository;
import com.yawei.stockinfoservice.repository.UserStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserStockRepository userStockRepository;

    @Transactional
    public UserResponse createUser(UserRequest request) {
        if (userRepository.existsByLineUserId(request.getLineUserId())) {
            throw new ConflictException("lineUserId already registered: " + request.getLineUserId());
        }
        User user = new User(request.getName(), request.getLineUserId());
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long userId) {
        User user = findUser(userId);
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse addStock(Long userId, String stockCode) {
        User user = findUser(userId);
        UserStockId id = new UserStockId(userId, stockCode.toUpperCase());

        if (!userStockRepository.existsById(id)) {
            userStockRepository.save(new UserStock(user, stockCode.toUpperCase()));
        }

        return UserResponse.from(userRepository.findById(userId).orElseThrow());
    }

    @Transactional
    public void removeStock(Long userId, String stockCode) {
        findUser(userId);
        UserStockId id = new UserStockId(userId, stockCode.toUpperCase());
        userStockRepository.deleteById(id);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }
}
