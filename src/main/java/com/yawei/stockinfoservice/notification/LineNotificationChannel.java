package com.yawei.stockinfoservice.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class LineNotificationChannel implements NotificationChannel {

    private static final String CHANNEL_NAME = "LINE";

    private final RestClient restClient;
    private final String channelAccessToken;
    private final String apiUrl;

    public LineNotificationChannel(
            @Value("${line.bot.channel-access-token}") String channelAccessToken,
            @Value("${line.bot.api-url}") String apiUrl) {
        this.channelAccessToken = channelAccessToken;
        this.apiUrl = apiUrl;
        this.restClient = RestClient.create();
    }

    @Override
    public void send(String lineUserId, String message) {
        if (channelAccessToken == null || channelAccessToken.isBlank()) {
            log.warn("LINE_CHANNEL_ACCESS_TOKEN not configured — skipping notification to {}", lineUserId);
            return;
        }

        var body = new PushRequest(lineUserId, new Message[]{new Message("text", message)});

        try {
            restClient.post()
                    .uri(apiUrl)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + channelAccessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();

            log.info("LINE notification sent to {}", lineUserId);
        } catch (Exception e) {
            log.error("Failed to send LINE notification to {}: {}", lineUserId, e.getMessage());
            throw new RuntimeException("LINE notification failed for user " + lineUserId, e);
        }
    }

    @Override
    public String channelName() {
        return CHANNEL_NAME;
    }

    record Message(String type, String text) {}

    record PushRequest(String to, Message[] messages) {}
}
