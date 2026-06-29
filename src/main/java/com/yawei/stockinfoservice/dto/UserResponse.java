package com.yawei.stockinfoservice.dto;

import com.yawei.stockinfoservice.domain.User;
import lombok.Data;

import java.util.List;

@Data
public class UserResponse {

    private Long id;
    private String name;
    private String lineUserId;
    private List<String> stockCodes;

    public static UserResponse from(User user) {
        var response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setLineUserId(user.getLineUserId());
        response.setStockCodes(
                user.getUserStocks().stream()
                        .map(us -> us.getId().getStockCode())
                        .toList()
        );
        return response;
    }
}
