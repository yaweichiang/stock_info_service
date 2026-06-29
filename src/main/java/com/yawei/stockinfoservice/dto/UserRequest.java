package com.yawei.stockinfoservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserRequest {

    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "lineUserId is required")
    private String lineUserId;
}
