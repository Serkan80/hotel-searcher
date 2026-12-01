package org.acme.rest.dto;

import io.vertx.core.json.JsonObject;
import org.jboss.resteasy.reactive.ClientWebApplicationException;

import java.time.LocalDate;
import java.util.List;

import static java.util.Objects.requireNonNullElse;

public record HotelResponse(
        String hotelName,
        String city,
        LocalDate from,
        LocalDate to,
        int maxPersons,
        List<HotelRoom> rooms,
        String errorMessage
) {
    public static HotelResponse mapToErrorResponse(String hotelName, String errorMessage) {
        return new HotelResponse(hotelName, null, null, null, -1, List.of(), errorMessage);
    }

    public static HotelResponse mapResponse(JsonObject response) {
        if (response.isEmpty() || response.size() == 1) {
            var msg = requireNonNullElse(response.getString("error"), "No matching results found");
            throw new ClientWebApplicationException(msg);
        }

        var rooms = response.getJsonArray("availableRooms").stream()
                .map(o -> (JsonObject) o)
                .map(room -> new HotelRoom(
                        room.getString("roomId"),
                        room.getString("type"),
                        room.getInteger("pricePerNight"),
                        room.getInteger("bedCount")
                ))
                .toList();

        return new HotelResponse(
                response.getString("hotel"),
                response.getString("city"),
                LocalDate.parse(response.getJsonObject("query").getString("startDate")),
                LocalDate.parse(response.getJsonObject("query").getString("endDate")),
                response.getJsonObject("query").getInteger("persons"),
                rooms,
                null
        );
    }

    public record HotelRoom(String roomId, String type, int pricePerNight, int bedCount) {
    }
}
