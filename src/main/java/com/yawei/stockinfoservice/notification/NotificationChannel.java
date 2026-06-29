package com.yawei.stockinfoservice.notification;

/**
 * Abstraction for push notification channels.
 * Implement this to add Discord, Telegram, email, etc.
 */
public interface NotificationChannel {

    /**
     * @param recipientId channel-specific user identifier (e.g. LINE userId, Discord userId)
     * @param message     plain-text message content
     */
    void send(String recipientId, String message);

    /** Identifies this channel for routing and dedup logging. */
    String channelName();
}
