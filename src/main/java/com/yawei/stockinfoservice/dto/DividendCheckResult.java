package com.yawei.stockinfoservice.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DividendCheckResult {

    private int stocksFetched;
    private int dividendsUpserted;
    private int notificationsSent;
    private int notificationsSkipped;
    private String message;
}
