package com.travel_service.controller;

import com.travel_service.dto.TravelDTO;
import com.travel_service.service.TravelService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/travels")
public class TravelController {

    private final TravelService travelService;

    public TravelController(TravelService travelService) {
        this.travelService = travelService;
    }

    // ================= CRUD =================

    @PostMapping
    public ResponseEntity<TravelDTO> createTravel(@Valid @RequestBody TravelDTO dto) {
        return ResponseEntity.ok(travelService.createTravel(dto));
    }

    @GetMapping
    public ResponseEntity<List<TravelDTO>> getAllTravels() {
        return ResponseEntity.ok(travelService.getAllTravels());
    }

    @GetMapping("/my")
    public ResponseEntity<List<TravelDTO>> getMyTravels() {
        return ResponseEntity.ok(travelService.getMyTravels());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TravelDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(travelService.getTravelById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TravelDTO> update(@PathVariable Long id,
                                            @Valid @RequestBody TravelDTO dto) {
        return ResponseEntity.ok(travelService.updateTravel(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        travelService.deleteTravel(id);
        return ResponseEntity.ok("Deleted successfully");
    }

    // ================= ELASTICSEARCH =================

    @GetMapping("/search/es")
    public ResponseEntity<List<TravelDTO>> elasticSearch(@RequestParam String keyword) {
        return ResponseEntity.ok(travelService.searchElastic(keyword));
    }

    @GetMapping("/search/es/autocomplete")
    public ResponseEntity<List<String>> autocomplete(@RequestParam String prefix) {
        return ResponseEntity.ok(travelService.autocomplete(prefix));
    }

    // ================= RECOMMENDATIONS (NEW REQUIRED FEATURE) =================

    @GetMapping("/recommendations")
    public ResponseEntity<List<TravelDTO>> getRecommendations() {
        return ResponseEntity.ok(travelService.getRecommendations());
    }

    // ================= GRAPH ACTIONS =================

    @PutMapping("/{travelId}/book")
    public ResponseEntity<Void> bookTravel(@PathVariable Long travelId,
                                           @RequestParam Long userId) {
        travelService.addBookedUser(travelId, userId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{travelId}/participate")
    public ResponseEntity<Void> participate(@PathVariable Long travelId,
                                            @RequestParam Long userId) {
        travelService.addParticipant(travelId, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{travelId}/subscribers")
    public ResponseEntity<List<Long>> getSubscribers(@PathVariable Long travelId) {
        return ResponseEntity.ok(travelService.getSubscribers(travelId));
    }

    // ================= FILTERS =================

    @GetMapping("/search")
    public ResponseEntity<List<TravelDTO>> searchByLocation(@RequestParam String location) {
        return ResponseEntity.ok(travelService.searchByLocation(location));
    }

    @GetMapping("/filter/price")
    public ResponseEntity<List<TravelDTO>> filterByPrice(@RequestParam double min,
                                                          @RequestParam double max) {
        return ResponseEntity.ok(travelService.filterByPrice(min, max));
    }

    @GetMapping("/filter/duration")
    public ResponseEntity<List<TravelDTO>> filterByDuration(@RequestParam int duration) {
        return ResponseEntity.ok(travelService.filterByDuration(duration));
    }

    // ================= SEATS =================

    @PutMapping("/{id}/reserve")
    public ResponseEntity<String> reserveSeats(@PathVariable Long id,
                                               @RequestParam(defaultValue = "1") int seats) {
        travelService.reserveSeats(id, seats);
        return ResponseEntity.ok("Seats reserved successfully");
    }

    @PutMapping("/{id}/release")
    public ResponseEntity<String> releaseSeats(@PathVariable Long id,
                                               @RequestParam(defaultValue = "1") int seats) {
        travelService.releaseSeats(id, seats);
        return ResponseEntity.ok("Seats released successfully");
    }

    // ================= ANALYTICS =================

    @GetMapping("/internal/travel-manager-map")
    public ResponseEntity<Map<Long, Long>> travelManagerMap() {
        return ResponseEntity.ok(travelService.getTravelManagerMap());
    }
}