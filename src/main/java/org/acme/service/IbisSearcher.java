package org.acme.service;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.clients.IbisClient;
import org.acme.rest.dto.HotelResponse;
import org.acme.rest.dto.HotelSearchParams;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class IbisSearcher implements HotelSearcher {

    @RestClient
    IbisClient client;

    @Override
    public String getId() {
        return "ibis";
    }

    @Override
    public Uni<HotelResponse> search(HotelSearchParams search) {
        return search(() -> this.client.searchRooms(search.city(), search.startDate(), search.endDate(), search.persons()));
    }
}
