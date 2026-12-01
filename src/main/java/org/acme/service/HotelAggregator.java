package org.acme.service;

import io.quarkus.logging.Log;
import io.smallrye.mutiny.Multi;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.acme.rest.dto.HotelResponse;
import org.acme.rest.dto.HotelSearchParams;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class HotelAggregator {

    @ConfigProperty(name = "hotels.whitelist")
    List<String> enabledHotels;

    @Any
    @Inject
    Instance<HotelSearcher> hotels;

    Map<String, List<HotelResponse>> cache = new ConcurrentHashMap<>();

    public Multi<HotelResponse> search(HotelSearchParams params) {
        var cached = params.city() != null ? this.cache.get(params.city()) : List.<HotelResponse>of();
        var containsHotels = containsHotelsForPeriod(params, cached);

        if (containsHotels) {
            Log.infof("Returning from cache: %s, start: %s, end: %s", params.city(), params.startDate(), params.endDate());
            return Multi.createFrom().iterable(cached);
        }

        return searchAndCache(params);
    }

    private static boolean containsHotelsForPeriod(HotelSearchParams params, List<HotelResponse> cached) {
        return cached != null && cached.stream().anyMatch(resp ->
              (resp.from().isBefore(params.startDate()) || resp.from().isEqual(params.startDate()))
               && (resp.to().isAfter(params.endDate()) || resp.to().isEqual(params.endDate()))
        );
    }

    private Multi<HotelResponse> searchAndCache(HotelSearchParams params) {
        return Multi.createFrom().iterable(this.hotels)
                .filter(service -> this.enabledHotels.contains(service.getId()))
                .onItem().transformToUniAndMerge(service -> service.search(params))
                .invoke(response -> {
                    Log.infof("saving response to cache: %s, %s", params.city(), response);
                    this.cache.computeIfAbsent(params.city(), _ -> Collections.synchronizedList(new ArrayList<>())).add(response);
                });
    }
}
