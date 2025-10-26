package edu.uni.webtours.controller;

import edu.uni.webtours.models.Tour;
import edu.uni.webtours.models.TourBooking;
import edu.uni.webtours.repository.TourBookingRepository;
import edu.uni.webtours.repository.TourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@RestController
@RequestMapping("/api")
public class TourBookingController {

    @Autowired
    private TourBookingRepository tourBookingRepository;

    @Autowired
    private TourRepository tourRepository;

    // Giữ nguyên endpoint hiện có
    @GetMapping("/available-dates")
    public ResponseEntity<List<String>> getAvailableDates(@RequestParam("tourId") Long tourId) {
        try {
            LocalDate ngayKhoiHanh = tourRepository.findNgayKhoiHanhLocalDateByTourId(tourId);
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            List<String> availableDatesStr = new ArrayList<>();
            if (ngayKhoiHanh != null) {
                Date ngayKhoiHanhDate = Date.from(ngayKhoiHanh.atStartOfDay(ZoneId.systemDefault()).toInstant());
                availableDatesStr.add(dateFormat.format(ngayKhoiHanhDate));
            }
            System.out.println("Available dates for tour " + tourId + ": " + availableDatesStr);
            return ResponseEntity.ok(availableDatesStr);
        } catch (Exception e) {
            System.err.println("Error fetching dates: " + e.getMessage());
            return ResponseEntity.badRequest().body(null);
        }
    }

    // Thêm endpoint mới để lấy ngày khởi hành với phản hồi chi tiết hơn
    @GetMapping("/available-dates-detailed")
    public ResponseEntity<Map<String, Object>> getAvailableDatesDetailed(@RequestParam("tourId") Long tourId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Kiểm tra tour có tồn tại không
            Optional<Tour> tourOptional = tourRepository.findById(tourId);
            if (tourOptional.isEmpty()) {
                response.put("success", false);
                response.put("error", "Tour with ID " + tourId + " not found");
                return ResponseEntity.badRequest().body(response);
            }

            // Lấy ngày khởi hành
            LocalDate ngayKhoiHanh = tourRepository.findNgayKhoiHanhLocalDateByTourId(tourId);
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            List<String> availableDatesStr = new ArrayList<>();
            if (ngayKhoiHanh != null) {
                Date ngayKhoiHanhDate = Date.from(ngayKhoiHanh.atStartOfDay(ZoneId.systemDefault()).toInstant());
                availableDatesStr.add(dateFormat.format(ngayKhoiHanhDate));
            } else {
                response.put("success", false);
                response.put("error", "No departure date available for tour ID " + tourId);
                return ResponseEntity.ok(response);
            }

            // Phản hồi thành công
            response.put("success", true);
            response.put("dates", availableDatesStr);
            System.out.println("Available dates for tour " + tourId + ": " + availableDatesStr);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error fetching dates: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Error fetching dates: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/save-tour-booking")
    public ResponseEntity<Map<String, Object>> saveTourBooking(@RequestBody Map<String, Object> request) {
        try {
            String tourIdStr = request.get("tourId").toString();
            if (tourIdStr == null || tourIdStr.trim().isEmpty()) {
                throw new IllegalArgumentException("Tour ID is required");
            }
            Long tourId;
            try {
                tourId = Long.parseLong(tourIdStr);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid Tour ID format");
            }

            String selectedDateStr = request.get("selectedDate").toString();
            String customerName = request.get("customerName").toString();
            String customerEmail = request.get("customerEmail").toString();
            String customerPhone = request.get("customerPhone").toString();
            Integer numberOfPeople = Integer.parseInt(request.get("numberOfPeople").toString());

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date selectedDate = dateFormat.parse(selectedDateStr);

            Tour tour = tourRepository.findById(tourId)
                    .orElseThrow(() -> new RuntimeException("Tour not found"));

            BigDecimal totalCost = tour.getChiPhi().multiply(BigDecimal.valueOf(numberOfPeople));

            TourBooking booking = new TourBooking();
            booking.setTour(tour);
            booking.setNgayKhoiHanh(selectedDate);
            booking.setCustomerName(customerName);
            booking.setCustomerEmail(customerEmail);
            booking.setCustomerPhone(customerPhone);
            booking.setNumberOfPeople(numberOfPeople);
            booking.setBookingDate(new Date());
            booking.setTotalCost(totalCost);
            booking.setStatus("PENDING");

            tourBookingRepository.save(booking);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}