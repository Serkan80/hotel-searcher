package org.acme.rest;

import io.quarkus.logging.Log;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.Map;

import static jakarta.ws.rs.core.Response.Status.INTERNAL_SERVER_ERROR;
import static java.util.Objects.requireNonNullElse;
import static org.jboss.resteasy.reactive.RestResponse.Status.BAD_REQUEST;

public class ExceptionMapper {

    @ServerExceptionMapper(priority = 1)
    public RestResponse<Map<String, Object>> toResponse(WebApplicationException e) {
        var status = requireNonNullElse(e.getResponse().getStatusInfo(), Response.Status.BAD_REQUEST);
        var message = requireNonNullElse(getMessage(e), "No error errorMessage was provided");
        Log.error(message);

        return RestResponse.status(
                status, Map.of(
                        "errorMessage", message,
                        "status", status.getStatusCode(),
                        "exception", e.getClass().getName()
                )
        );
    }

    @ServerExceptionMapper(priority = 2)
    public RestResponse<Map<String, Object>> toResponse(ConstraintViolationException e) {
        var violations = JsonArray.of();
        e.getConstraintViolations().forEach(v -> {
            var entry = new JsonObject()
                    .put("bean", v.getLeafBean().getClass().getName())
                    .put("errorMessage", v.getMessage())
                    .put("field", v.getPropertyPath().toString());
            violations.add(entry);
        });

        Log.errorf("Validation Exceptions occured: %s", violations);

        return RestResponse.status(
                BAD_REQUEST, Map.of(
                        "status", 400,
                        "errorMessage", requireNonNullElse(e.getMessage(), "No error errorMessage was provided"),
                        "exception", e.getClass().getName(),
                        "violations", violations
                )
        );
    }

    @ServerExceptionMapper(priority = 3)
    public RestResponse<Map<String, Object>> toResponse(Exception e) {
        var message = requireNonNullElse(getMessage(e), "No error errorMessage was provided");
        Log.error(message);

        return RestResponse.status(
                INTERNAL_SERVER_ERROR, Map.of(
                        "errorMessage", message,
                        "status", 500,
                        "exception", e.getClass().getName()
                )
        );
    }

    public static String getMessage(Throwable e) {
        var result = e.getMessage();
        var cause = e.getCause();
        var maxDepth = 3;
        while (cause != null && maxDepth-- > 0) {
            if (cause.getMessage() == null || cause.getMessage().isBlank()) {
                break;
            }
            result = cause.getMessage();
            cause = cause.getCause();
        }
        return result;
    }
}
