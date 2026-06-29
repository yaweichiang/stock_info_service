package com.yawei.stockinfoservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Maps one record from TWSE Open API GET /v1/exchangeReport/TWT49U
 * Field names match the TWSE JSON response keys.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TwseDividendItem {

    @JsonProperty("Code")
    private String stockCode;

    @JsonProperty("Name")
    private String stockName;

    /** Ex-dividend date in "YYYY/MM/DD" or "YYYYMMDD" format */
    @JsonProperty("CashExDividendTradingDate")
    private String cashExDividendDate;

    /** Cash dividend per share (e.g. "3.5000") */
    @JsonProperty("CashEarningDividend")
    private String cashEarningDividend;

    @JsonProperty("CashStatutoryReserveDividend")
    private String cashStatutoryReserveDividend;

    /** Stock dividend per share */
    @JsonProperty("StockEarningDividend")
    private String stockEarningDividend;

    @JsonProperty("StockStatutoryReserveDividend")
    private String stockStatutoryReserveDividend;

    /** Payment date in "YYYY/MM/DD" format */
    @JsonProperty("CashDividendPayableDate")
    private String cashDividendPayableDate;
}
