package com.booking_service.service;

import com.booking_service.dto.*;
import com.booking_service.exception.*;
import com.booking_service.model.*;
import com.booking_service.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingJpaRepository jpaRepo;
    private final BookingNeo4jRepository neoRepo;
    private final RestTemplate restTemplate;

    private static final String PAYMENT_SERVICE = "http://PAYMENT-SERVICE/api/payments";
    private static final String TRAVEL_SERVICE = "http://TRAVEL-SERVICE/api/travels";

    // ================= JWT =================

    private Jwt getJwt() {
        return (Jwt) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    private String getUserId() {
        return getJwt().getClaimAsString("userId");
    }

    // ================= SUBSCRIBE =================

    @Transactional
    public BookingDTO subscribe(Long travelId, String provider) {

        String userId = getUserId();

        if (jpaRepo.existsByUserIdAndTravelIdAndStatus(
                userId, travelId, BookingStatus.ACTIVE)) {
            throw new DuplicateBookingException();
        }

        BookingEntity entity = new BookingEntity();
        entity.setTravelId(travelId);
        entity.setUserId(userId);
        entity.setBookingDate(LocalDate.now());
        entity.setStatus(BookingStatus.PENDING_PAYMENT);

        entity = jpaRepo.save(entity);

        // reserve seat
        try {
            restTemplate.exchange(
                    TRAVEL_SERVICE + "/" + travelId + "/reserve?seats=1",
                    HttpMethod.PUT,
                    new HttpEntity<>(authHeaders()),
                    Void.class
            );
        } catch (Exception e) {
            throw new ExternalServiceException("Travel reservation failed");
        }

        TravelDTO travel = fetchSingleTravel(travelId);

        PaymentRequestDTO paymentRequest = new PaymentRequestDTO();
        paymentRequest.setBookingId(entity.getId());
        paymentRequest.setAmount(travel.getPrice());
        paymentRequest.setCurrency("USD");
        paymentRequest.setProvider(provider);

        PaymentResponseDTO paymentResponse;

        try {
            HttpHeaders headers = authHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            paymentResponse = restTemplate.exchange(
                    PAYMENT_SERVICE,
                    HttpMethod.POST,
                    new HttpEntity<>(paymentRequest, headers),
                    PaymentResponseDTO.class
            ).getBody();

        } catch (Exception e) {
            throw new ExternalServiceException("Payment creation failed");
        }

        BookingNode node = new BookingNode();
        node.setBookingId(entity.getId());
        node.setTravelId(travelId);
        node.setNotes("Pending payment");
        neoRepo.save(node);

        BookingDTO dto = mapToDTO(entity);

        if (paymentResponse != null) {
            dto.setApprovalUrl(paymentResponse.getApprovalUrl());
        }

        return dto;
    }

    // ================= PAYMENT =================

    @Transactional
    public void confirmPayment(Long bookingId) {

        BookingEntity booking = jpaRepo.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        booking.setStatus(BookingStatus.ACTIVE);
        jpaRepo.save(booking);

        neoRepo.createBookingRelation(
                Long.valueOf(booking.getUserId()),
                booking.getTravelId()
        );
    }

    // ================= UNSUBSCRIBE =================

    @Transactional
    public void unsubscribe(Long bookingId) {

        String userId = getUserId();

        BookingEntity booking = jpaRepo.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        if (!booking.getUserId().equals(userId)) {
            throw new UnauthorizedBookingAccessException();
        }

        booking.setStatus(BookingStatus.CANCELLED);
        jpaRepo.save(booking);

        Long userIdLong = Long.valueOf(userId);
        Long travelId = booking.getTravelId();

        neoRepo.deleteBookingRelation(userIdLong, travelId);
        neoRepo.deleteParticipationRelation(userIdLong, travelId);

        try {
            restTemplate.exchange(
                    TRAVEL_SERVICE + "/" + travelId + "/release?seats=1",
                    HttpMethod.PUT,
                    new HttpEntity<>(authHeaders()),
                    Void.class
            );
        } catch (Exception e) {
            throw new ExternalServiceException("Seat release failed");
        }
    }

    // ================= BOOKINGS =================

    public List<BookingDTO> getActiveBookings() {
        String userId = getUserId();

        return jpaRepo.findAll().stream()
                .filter(b -> b.getUserId().equals(userId))
                .filter(b -> b.getStatus() == BookingStatus.ACTIVE)
                .map(this::mapToDTO)
                .toList();
    }

    public List<BookingDTO> getPastBookings() {
        String userId = getUserId();

        return jpaRepo.findAll().stream()
                .filter(b -> b.getUserId().equals(userId))
                .filter(b -> b.getStatus() == BookingStatus.COMPLETED
                        || b.getStatus() == BookingStatus.CANCELLED)
                .map(this::mapToDTO)
                .toList();
    }

    public List<BookingDTO> getAllBookings() {
        String userId = getUserId();

        return jpaRepo.findAll().stream()
                .filter(b -> b.getUserId().equals(userId))
                .map(this::mapToDTO)
                .toList();
    }

    // ================= SCHEDULER =================

    @Transactional
    public void markCompletedBookings() {

        List<BookingEntity> bookings = jpaRepo.findAll();
        Map<Long, TravelDTO> travels = fetchTravelData();

        for (BookingEntity b : bookings) {

            if (b.getStatus() != BookingStatus.ACTIVE) continue;

            TravelDTO t = travels.get(b.getTravelId());
            if (t == null) continue;

            if (t.getEndDate() != null &&
                    t.getEndDate().isBefore(LocalDate.now())) {

                b.setStatus(BookingStatus.COMPLETED);
                jpaRepo.save(b);
            }
        }
    }

    // ================= 🔥 FIXED ANALYTICS =================

    // REVENUE PER TRAVEL
    public Map<Long, Double> getRevenuePerTravel() {

        Map<Long, TravelDTO> travels = fetchTravelData();
        Map<Long, Double> result = new HashMap<>();

        for (BookingEntity b : jpaRepo.findAll()) {

            if (b.getStatus() != BookingStatus.ACTIVE) continue;

            TravelDTO t = travels.get(b.getTravelId());
            if (t == null) continue;

            result.merge(b.getTravelId(), t.getPrice(), Double::sum);
        }

        return result;
    }

    // BOOKING COUNT
    public Map<Long, Integer> getBookingCountPerTravel() {

        Map<Long, Integer> result = new HashMap<>();

        for (BookingEntity b : jpaRepo.findAll()) {

            if (b.getStatus() != BookingStatus.ACTIVE) continue;

            result.merge(b.getTravelId(), 1, Integer::sum);
        }

        return result;
    }

    // 🔥 FIXED MANAGER INCOME (ROBUST)
    public Map<Long, Double> getIncomePerTravel() {

        Map<Long, TravelDTO> travels = fetchTravelData();
        Map<Long, Double> result = new HashMap<>();
    
        for (BookingEntity b : jpaRepo.findAll()) {
    
            if (b.getStatus() != BookingStatus.ACTIVE) continue;
    
            TravelDTO t = travels.get(b.getTravelId());
            if (t == null) continue;
    
            result.merge(
                    b.getTravelId(),
                    t.getPrice(),
                    Double::sum
            );
        }
    
        return result;
    }
// ================= MONTHLY INCOME =================

    public List<Map<String, Object>> getMonthlyIncome(String month) {

        Map<Long, TravelDTO> travels = fetchTravelData();
        Map<Long, Double> income = new HashMap<>();

        for (BookingEntity b : jpaRepo.findAll()) {

            if (b.getStatus() != BookingStatus.ACTIVE) continue;
            if (b.getBookingDate() == null) continue;

            String bookingMonth = b.getBookingDate().toString().substring(0, 7);
            if (!bookingMonth.equals(month)) continue;

            TravelDTO t = travels.get(b.getTravelId());
            if (t == null) continue;

            try {
                Long managerId = Long.parseLong(t.getUserId());

                income.merge(managerId, t.getPrice(), Double::sum);

            } catch (Exception ignored) {}
        }

        return income.entrySet().stream()
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("managerId", e.getKey());
                    m.put("income", e.getValue());
                    return m;
                })
                .toList();
    }

    // ================= HELPERS =================

    private TravelDTO fetchSingleTravel(Long id) {
        return restTemplate.exchange(
                TRAVEL_SERVICE + "/" + id,
                HttpMethod.GET,
                new HttpEntity<>(authHeaders()),
                TravelDTO.class
        ).getBody();
    }

    private Map<Long, TravelDTO> fetchTravelData() {

        TravelDTO[] list = restTemplate.exchange(
                TRAVEL_SERVICE,
                HttpMethod.GET,
                new HttpEntity<>(authHeaders()),
                TravelDTO[].class
        ).getBody();

        if (list == null) return new HashMap<>();

        return Arrays.stream(list)
                .collect(Collectors.toMap(TravelDTO::getId, t -> t));
    }

    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(getJwt().getTokenValue());
        return headers;
    }

    private BookingDTO mapToDTO(BookingEntity entity) {
        BookingDTO dto = new BookingDTO();
        dto.setId(entity.getId());
        dto.setTravelId(entity.getTravelId());
        dto.setBookingDate(entity.getBookingDate());
        dto.setStatus(entity.getStatus().name());
        return dto;
    }

    public boolean isUserAllowed(String userId, Long travelId) {
        return jpaRepo.existsByUserIdAndTravelIdAndStatus(userId, travelId, BookingStatus.ACTIVE)
                || jpaRepo.existsByUserIdAndTravelIdAndStatus(userId, travelId, BookingStatus.COMPLETED);
    }
}