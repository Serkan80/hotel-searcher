package org.acme.service;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.clients.VanDerValkClient;
import org.acme.rest.dto.HotelResponse;
import org.acme.rest.dto.HotelSearchParams;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class VanDerValkSearcher implements HotelSearcher {

    @RestClient
    VanDerValkClient client;

    @Override
    public String getId() {
        return "valk";
    }

    @Override
    public Uni<HotelResponse> search(HotelSearchParams search) {
        return search(() -> this.client.searchRooms(search.startDate(), search.endDate(), search.city(), search.persons()));
    }
}
