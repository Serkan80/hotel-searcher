package org.acme.clients;

import io.quarkus.oidc.client.filter.OidcClientFilter;
import io.smallrye.mutiny.Uni;
import io.vertx.core.json.JsonObject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.openapi.annotations.extensions.Extension;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.jboss.resteasy.reactive.RestPath;
import org.jboss.resteasy.reactive.RestQuery;

import java.time.LocalDate;

import static io.quarkiverse.wiremock.autostub.WiremockAutoStubConstants.EXAMPLE;
import static io.quarkiverse.wiremock.autostub.WiremockAutoStubConstants.PATH;
import static io.quarkiverse.wiremock.autostub.WiremockAutoStubConstants.QUERYPARAM;

@Path("/api/ibis")
@OidcClientFilter
@RegisterRestClient(configKey = "ibis")
public interface IbisClient {

    @GET
    @Path("/{city}")
    @APIResponses({
            @APIResponse(responseCode = "200", extensions = {
                    @Extension(name = PATH + "city", value = ".*"),
                    @Extension(name = QUERYPARAM + "startDate", value = "matches:.*"),
                    @Extension(name = QUERYPARAM + "endDate", value = "matches:.*"),
                    @Extension(name = QUERYPARAM + "persons", value = "matches:.*"),
                    @Extension(name = EXAMPLE, value = """
                                                       {
                                                         "hotel": "Ibis",
                                                         "city": "{{request.pathSegments.[2]}}",
                                                         "query": {
                                                           "startDate": "{{request.query.startDate}}",
                                                           "endDate": "{{request.query.endDate}}",
                                                           "persons": {{randomInt lower=1 upper=3}}
                                                         },
                                                         "availableRooms":
                                                         [
                                                           {{#each (range 5 (randomInt lower=6 upper=10))}}
                                                           {
                                                             "roomId": "{{randomValue type='UUID'}}",
                                                             "type": "{{pickRandom 'Single' 'Double' 'Suite' 'Deluxe' 'Executive'}}",
                                                             "pricePerNight": {{randomInt lower=80 upper=350}},
                                                             "bedCount": {{randomInt lower=1 upper=3}}
                                                           }{{#unless @last}},{{/unless}}
                                                           {{/each}}
                                                         ]
                                                       }
                                                       """),
            })
    })
    Uni<JsonObject> searchRooms(@RestPath String city, @RestQuery LocalDate startDate, @RestQuery LocalDate endDate, @RestQuery int persons);
}
