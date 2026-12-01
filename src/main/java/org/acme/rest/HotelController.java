package org.acme.rest;

import io.smallrye.mutiny.Multi;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.acme.rest.dto.HotelResponse;
import org.acme.rest.dto.HotelSearchParams;
import org.acme.service.HotelAggregator;
import org.jboss.resteasy.reactive.RestStreamElementType;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Path("/hotels")
public class HotelController {

    @Inject
    HotelAggregator aggregrator;

    @GET
    @RestStreamElementType(APPLICATION_JSON)
    public Multi<HotelResponse> search(@BeanParam HotelSearchParams params) {
        return this.aggregrator.search(params);
    }
}
