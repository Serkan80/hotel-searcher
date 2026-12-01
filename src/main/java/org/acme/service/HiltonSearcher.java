package org.acme.service;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.clients.HiltonClient;
import org.acme.rest.dto.HotelResponse;
import org.acme.rest.dto.HotelSearchParams;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class HiltonSearcher implements HotelSearcher {

    @RestClient
    HiltonClient client;

    @Override
    public String getId() {
        return "hilton";
    }

    @Override
    public Uni<HotelResponse> search(HotelSearchParams search) {
        return search(() -> this.client.searchRooms(search.startDate(), search.endDate(), search.city(), search.persons()));
    }
}
