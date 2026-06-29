-- Users table
CREATE TABLE IF NOT EXISTS users (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    line_user_id VARCHAR(50) UNIQUE NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- User stock watchlist
CREATE TABLE IF NOT EXISTS user_stock (
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    stock_code  VARCHAR(10) NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, stock_code)
);

-- Dividend information fetched from TWSE/TPEX
CREATE TABLE IF NOT EXISTS dividend_info (
    id                BIGSERIAL PRIMARY KEY,
    stock_code        VARCHAR(10)    NOT NULL,
    stock_name        VARCHAR(100),
    ex_dividend_date  DATE,
    cash_dividend     NUMERIC(10, 4) DEFAULT 0,
    stock_dividend    NUMERIC(10, 4) DEFAULT 0,
    payment_date      DATE,
    source            VARCHAR(20)    NOT NULL DEFAULT 'TWSE',
    fetched_at        TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_at        TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP      NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_dividend_stock_exdate UNIQUE (stock_code, ex_dividend_date)
);

-- Notification log to prevent duplicate sends
CREATE TABLE IF NOT EXISTS notification_log (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id),
    stock_code      VARCHAR(10) NOT NULL,
    ex_dividend_date DATE NOT NULL,
    channel         VARCHAR(20) NOT NULL DEFAULT 'LINE',
    sent_at         TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_notification UNIQUE (user_id, stock_code, ex_dividend_date, channel)
);

CREATE INDEX idx_user_stock_code ON user_stock(stock_code);
CREATE INDEX idx_dividend_stock_code ON dividend_info(stock_code);
CREATE INDEX idx_dividend_ex_date ON dividend_info(ex_dividend_date);
CREATE INDEX idx_notification_log_user ON notification_log(user_id);
