package org.acme.service;

import io.quarkus.logging.Log;
import io.smallrye.mutiny.Uni;
import io.vertx.core.json.JsonObject;
import org.acme.rest.dto.HotelResponse;
import org.acme.rest.dto.HotelSearchParams;
import org.jboss.resteasy.reactive.ClientWebApplicationException;

import java.util.function.Supplier;

import static java.util.Objects.requireNonNullElse;
import static org.acme.rest.ExceptionMapper.getMessage;

public interface HotelSearcher {

    String getId();

    Uni<HotelResponse> search(HotelSearchParams search);

    default Uni<HotelResponse> search(Supplier<Uni<JsonObject>> restClient) {
        return restClient.get()
                .map(HotelResponse::mapResponse)
                .onFailure(ClientWebApplicationException.class).recoverWithItem(e -> {
                    var message = requireNonNullElse(e.getResponse().readEntity(String.class), "No response");
                    var format = "ClientWebApplicationException(hotel=%s, status=%d, message=%s)".formatted(getId(), e.getResponse().getStatus(), message);
                    return errorResponse(format, message);
                })
                .onFailure().recoverWithItem(e -> {
                    var message = getMessage(e);
                    var format = "Exception(hotel=%s, class=%s, message=%s)".formatted(getId(), e.getClass().getSimpleName(), message);
                    return errorResponse(format, message);
                });
    }

    private HotelResponse errorResponse(String logMessage, String clientMessage) {
        Log.error(logMessage);
        return HotelResponse.mapToErrorResponse(getId(), clientMessage);
    }
}
