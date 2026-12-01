package org.acme.rest;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import io.vertx.core.json.JsonObject;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import net.datafaker.Faker;
import org.jboss.resteasy.reactive.RestQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static jakarta.ws.rs.core.MediaType.TEXT_HTML;

@Path("/pages")
@Authenticated
@Produces(TEXT_HTML)
public class PageController {

    Faker faker = new Faker(Locale.of("nl"));

    @Inject
    SecurityIdentity identity;

    @Inject
    Template index;

    @Inject
    Template login;

    @GET
    @PermitAll
    @Path("/login")
    public TemplateInstance login(@RestQuery Boolean error) {
        return this.login.data("error", error);
    }


    @GET
    @Path("/index")
    public TemplateInstance index() {
        return this.index.data("isAdmin", this.identity.hasRole("admin"));
    }

    @GET
    @Path("/fruits")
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
