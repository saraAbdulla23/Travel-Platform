package com.travel_service.service;

import com.travel_service.dto.TravelDTO;
import com.travel_service.model.*;
import com.travel_service.repository.*;
import com.travel_service.search.*;

import org.owasp.html.PolicyFactory;
import org.owasp.html.Sanitizers;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class TravelService {

    private final TravelJpaRepository jpaRepo;
    private final TravelNeo4jRepository neoRepo;
    private final TravelSearchRepository searchRepo;

    private static final PolicyFactory POLICY =
            Sanitizers.FORMATTING.and(Sanitizers.LINKS);

    public TravelService(TravelJpaRepository jpaRepo,
                         TravelNeo4jRepository neoRepo,
                         TravelSearchRepository searchRepo) {
        this.jpaRepo = jpaRepo;
        this.neoRepo = neoRepo;
        this.searchRepo = searchRepo;
    }

    // ================= SECURITY =================

    private Jwt getJwt() {
        return (Jwt) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    private String getUserId() {
        return getJwt().getClaimAsString("userId");
    }

    // ================= SANITIZATION =================

    private String sanitize(String input) {
        if (input == null) return null;
        return POLICY.sanitize(input.trim().replaceAll("\\p{Cntrl}", ""));
    }

    private List<String> sanitizeList(List<String> list) {
        if (list == null) return null;
        return list.stream().map(this::sanitize).toList();
    }

    // ================= ELASTIC MAPPING =================

    private TravelDocument mapToDocument(TravelEntity entity) {
        TravelDocument doc = new TravelDocument();
        doc.setId(entity.getId());
        doc.setLocation(entity.getLocation());
        doc.setAccommodation(entity.getAccommodation());
        doc.setTransportation(entity.getTransportation());
        doc.setPrice(entity.getPrice());
        doc.setDuration(entity.getDuration());
        return doc;
    }

    private TravelDTO mapDocToDTO(TravelDocument doc) {
        TravelDTO dto = new TravelDTO();
        dto.setId(doc.getId());
        dto.setLocation(doc.getLocation());
        dto.setAccommodation(doc.getAccommodation());
        dto.setTransportation(doc.getTransportation());
        dto.setPrice(doc.getPrice());
        dto.setDuration(doc.getDuration());
        return dto;
    }

    // ================= RECOMMENDATIONS =================

    public List<TravelDTO> getRecommendations() {
        return jpaRepo.findAll()
                .stream()
                .sorted(Comparator.comparing(TravelEntity::getPrice).reversed())
                .limit(10)
                .map(this::mapToDTO)
                .toList();
    }

    // ================= SUBSCRIBERS =================

    public List<Long> getSubscribers(Long travelId) {

        Set<Long> result = new HashSet<>();

        List<Long> booked = neoRepo.findBookedUsers(travelId);
        if (booked != null) result.addAll(booked);

        List<Long> participants = neoRepo.findParticipants(travelId);
        if (participants != null) result.addAll(participants);

        return new ArrayList<>(result);
    }

    // ================= GRAPH =================

    public void addBookedUser(Long travelId, Long userId) {
        neoRepo.createBookingRelation(userId, travelId);
    }

    public void addParticipant(Long travelId, Long userId) {
        neoRepo.createParticipationRelation(userId, travelId);
    }

    // ================= CREATE =================

    @Transactional
    public TravelDTO createTravel(TravelDTO dto) {

        TravelEntity entity = new TravelEntity();

        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
        entity.setDuration(dto.getDuration());
        entity.setAccommodation(sanitize(dto.getAccommodation()));
        entity.setTransportation(sanitize(dto.getTransportation()));
        entity.setLocation(sanitize(dto.getLocation()));
        entity.setPrice(dto.getPrice());
        entity.setCapacity(dto.getCapacity());
        entity.setUserId(getUserId());
        entity.setDestinations(dto.getDestinations());
        entity.setActivities(dto.getActivities());

        entity = jpaRepo.save(entity);

        TravelNode node = new TravelNode();
        node.setTravelId(entity.getId());
        node.setLocation(entity.getLocation());
        node.setPrice(entity.getPrice());
        node.setCapacity(entity.getCapacity());
        node.setDestinations(sanitizeList(dto.getDestinations()));
        node.setActivities(sanitizeList(dto.getActivities()));

        UserNode creator = new UserNode();
        creator.setId(Long.valueOf(getUserId()));
        node.setCreator(creator);

        neoRepo.save(node);
        neoRepo.createSimilarityForOne(entity.getId());

        searchRepo.save(mapToDocument(entity));

        dto.setId(entity.getId());
        dto.setUserId(entity.getUserId());

        return dto;
    }

    // ================= READ =================

    public List<TravelDTO> getAllTravels() {
        return jpaRepo.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    public TravelDTO getTravelById(Long id) {
        return mapToDTO(
                jpaRepo.findById(id)
                        .orElseThrow(() -> new RuntimeException("Travel not found"))
        );
    }

    // ================= UPDATE =================

    @Transactional
    public TravelDTO updateTravel(Long id, TravelDTO dto) {

        TravelEntity entity = jpaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Travel not found"));

        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
        entity.setDuration(dto.getDuration());
        entity.setAccommodation(sanitize(dto.getAccommodation()));
        entity.setTransportation(sanitize(dto.getTransportation()));
        entity.setLocation(sanitize(dto.getLocation()));
        entity.setPrice(dto.getPrice());
        entity.setCapacity(dto.getCapacity());
        entity.setDestinations(dto.getDestinations());
        entity.setActivities(dto.getActivities());

        jpaRepo.save(entity);

        neoRepo.createSimilarityForOne(id);
        searchRepo.save(mapToDocument(entity));

        return mapToDTO(entity);
    }

    // ================= DELETE =================

    @Transactional
    public void deleteTravel(Long id) {

        jpaRepo.deleteById(id);
        neoRepo.findByTravelId(id).ifPresent(neoRepo::delete);
        searchRepo.deleteById(id);
    }

    // ================= ELASTIC SEARCH =================

    public List<TravelDTO> searchElastic(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }

        String k = keyword.toLowerCase();

        return StreamSupport.stream(searchRepo.findAll().spliterator(), false)
                .filter(doc ->
                        (doc.getLocation() != null && doc.getLocation().toLowerCase().contains(k)) ||
                        (doc.getAccommodation() != null && doc.getAccommodation().toLowerCase().contains(k)) ||
                        (doc.getTransportation() != null && doc.getTransportation().toLowerCase().contains(k))
                )
                .map(this::mapDocToDTO)
                .toList();
    }

    public List<String> autocomplete(String prefix) {

        if (prefix == null || prefix.isBlank()) {
            return List.of();
        }

        String p = prefix.toLowerCase();

        return StreamSupport.stream(searchRepo.findAll().spliterator(), false)
                .map(TravelDocument::getLocation)
                .filter(Objects::nonNull)
                .filter(l -> l.toLowerCase().startsWith(p))
                .distinct()
                .limit(8)
                .toList();
    }

    // ================= FILTERS =================

    public List<TravelDTO> searchByLocation(String location) {
        return jpaRepo.findByLocationContainingIgnoreCase(sanitize(location))
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    public List<TravelDTO> filterByPrice(double min, double max) {
        return jpaRepo.findByPriceBetween(min, max)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    public List<TravelDTO> filterByDuration(int duration) {
        return jpaRepo.findByDuration(duration)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ================= SEATS =================

    @Transactional
    public void reserveSeats(Long travelId, int seats) {

        TravelEntity entity = jpaRepo.findById(travelId)
                .orElseThrow(() -> new RuntimeException("Travel not found"));

        if (seats <= 0 || entity.getCapacity() < seats) {
            throw new RuntimeException("Invalid request");
        }

        entity.setCapacity(entity.getCapacity() - seats);
        jpaRepo.save(entity);
    }

    @Transactional
    public void releaseSeats(Long travelId, int seats) {

        TravelEntity entity = jpaRepo.findById(travelId)
                .orElseThrow(() -> new RuntimeException("Travel not found"));

        entity.setCapacity(entity.getCapacity() + seats);
        jpaRepo.save(entity);
    }

    // ================= MAPPING =================

    private TravelDTO mapToDTO(TravelEntity entity) {

        TravelDTO dto = new TravelDTO();
    
        dto.setId(entity.getId());
        dto.setStartDate(entity.getStartDate());
        dto.setEndDate(entity.getEndDate());
        dto.setDuration(entity.getDuration());
        dto.setAccommodation(entity.getAccommodation());
        dto.setTransportation(entity.getTransportation());
        dto.setLocation(entity.getLocation());
        dto.setPrice(entity.getPrice());
        dto.setCapacity(entity.getCapacity());
        dto.setUserId(entity.getUserId());
    
        // ✅ FIX: ADD THESE TWO LINES
        dto.setDestinations(entity.getDestinations());
        dto.setActivities(entity.getActivities());
    
        return dto;
    }

    // ================= ANALYTICS =================

    public Map<Long, Long> getTravelManagerMap() {
        return jpaRepo.findAll()
                .stream()
                .collect(Collectors.toMap(
                        TravelEntity::getId,
                        t -> Long.parseLong(t.getUserId())
                ));
    }

    // ================= MY TRAVELS =================

    public List<TravelDTO> getMyTravels() {

        String userId = getUserId();

        return jpaRepo.findAll()
                .stream()
                .filter(t -> t.getUserId().equals(userId))
                .map(this::mapToDTO)
                .toList();
    }
}