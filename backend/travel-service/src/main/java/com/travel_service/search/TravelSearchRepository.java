package com.travel_service.search;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface TravelSearchRepository extends ElasticsearchRepository<TravelDocument, Long> {

    // multi-field search fallback (safe)
    List<TravelDocument> findByLocationContainingOrAccommodationContainingOrTransportationContaining(
            String location,
            String accommodation,
            String transportation
    );

    List<TravelDocument> findByDestinationsContaining(String keyword);

    List<TravelDocument> findByActivitiesContaining(String keyword);

    // autocomplete
    List<TravelDocument> findBySuggestStartingWith(String prefix);
}