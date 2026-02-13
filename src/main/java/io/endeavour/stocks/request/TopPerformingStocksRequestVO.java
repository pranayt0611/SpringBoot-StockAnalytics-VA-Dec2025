package io.endeavour.stocks.request;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Schema(name = "TopPerformingStocksRequestVO", description = "Object that gets the limit and time period inputs for while performance for each stock needs to be calculated")
public class TopPerformingStocksRequestVO {

    @Positive(message = "Limit should always be a positive integer")
    @NotNull(message = "Limit value is mandatory and cannot be null")
    @Max(value = 20, message = "Limit cannot be more than 20")
    @Schema(name = "limit", description = "The Limit of number of Top Performing stocks to be returned. Must be Positive and the max value allowed is 20")
    private int limit;

    @NotNull(message = "From Date is mandatory and cannot be null")
    @Past(message = "From Date cannot be current Date or in the future")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(name = "fromDate", description = "Date that Represents the start of the period for which cumulative Returns needs to be Calculated," +
            "Cannot be greater than toDate and cannot be the current date or in the future", example = "2023-11-06")
    private LocalDate fromDate;

    @NotNull(message = "To Date is mandatory and cannot be null")
    @Past(message = "To Date cannot be current Date or in the future")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(name = "ToDate", description = "Date that Represents the start of the period for which cumulative Returns needs to be Calculated," +
            "Cannot be greater than fromDate and cannot be the current date or in the  future", example = "2023-11-07")
    private LocalDate toDate;

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public void setToDate(LocalDate toDate) {
        this.toDate = toDate;
    }

    @Override
    public String toString() {
        return "TopPerformingStocksRequestVO{" +
                "limit=" + limit +
                ", fromDate=" + fromDate +
                ", toDate=" + toDate +
                '}';
    }
}
