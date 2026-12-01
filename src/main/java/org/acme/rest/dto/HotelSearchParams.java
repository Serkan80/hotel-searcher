package org.acme.rest.dto;

import io.quarkus.logging.Log;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import org.jboss.resteasy.reactive.RestQuery;

import java.time.LocalDate;

public record HotelSearchParams(
        @RestQuery @NotBlank String city,
        @RestQuery @PastOrPresent LocalDate startDate,
        @RestQuery @FutureOrPresent LocalDate endDate,
        @RestQuery @Min(1) @Max(20) Integer persons
) {
    @AssertTrue
    public boolean validate() {
        if (city == null || city.isBlank()) {
            Log.error("City is required");
            return false;
        }
        if (startDate == null) {
            Log.error("Start date is required");
            return false;
        }
        if (endDate == null) {
            Log.error("End date is required");
            return false;
        }
        if (persons == null) {
            Log.error("Persons must be greater than 0");
            return false;
        }
        return true;
    }
}
