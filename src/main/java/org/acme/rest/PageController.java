package org.acme.rest;

import io.quarkus.qute.Template;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import io.vertx.core.json.JsonObject;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import net.datafaker.Faker;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static jakarta.ws.rs.core.MediaType.TEXT_HTML;

@Path("/")
@Authenticated
@Produces(TEXT_HTML)
public class PageController {

    Faker faker = new Faker(Locale.of("nl"));

    @Inject
    Template index;

    @Inject
    SecurityIdentity identity;

    @GET
    @Path("/index")
    public String index() {
        return this.index
                .data("admin", this.identity.hasRole("admin"))
                .data("user", this.identity.getPrincipal().getName())
                .render();
    }

    @GET
    @Path("/pages/fruits")
    @Produces(APPLICATION_JSON)
    public List<JsonObject> allFruits() {
        var size = 50;
        var result = new ArrayList<JsonObject>();

        for (int i = 0; i < size; i++) {
            result.add(JsonObject.of("name", this.faker.food().fruit(), "family", this.faker.greekPhilosopher().name()));
        }

        return result;
    }
}
