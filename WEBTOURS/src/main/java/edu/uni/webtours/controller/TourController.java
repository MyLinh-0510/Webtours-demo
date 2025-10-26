package edu.uni.webtours.controller;

import edu.uni.webtours.models.Destination;
import edu.uni.webtours.models.Tour;
import edu.uni.webtours.models.TourDetail;
import edu.uni.webtours.models.TourItinerary;
import edu.uni.webtours.repository.DestinationRepository;
import edu.uni.webtours.repository.TourRepository;
import edu.uni.webtours.service.DestinationService;
import edu.uni.webtours.service.TourService;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/tours")
public class TourController {

    @Autowired
    private TourRepository tourRepository;

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private TourService tourService;

    @Autowired
    private DestinationService destinationService;

    private static final Logger logger = LoggerFactory.getLogger(TourController.class);

    // Constructor for dependency injection
    public TourController(TourRepository tourRepository, DestinationService destinationService, TourService tourService, DestinationRepository destinationRepository) {
        this.tourRepository = tourRepository;
        this.destinationService = destinationService;
        this.tourService = tourService;
        this.destinationRepository = destinationRepository;
    }

    @GetMapping("/{destination}")
    public String showToursByDestination(
            @PathVariable String destination,
            @RequestParam(required = false) String budget,
            @RequestParam(required = false) String departureDate,
            @RequestParam(required = false) String transport,
            Model model,
            HttpServletResponse response) {

        // Prevent caching
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // Logging
        logger.info("Budget received: {}, Destination: {}, Departure Date: {}, Transport: {}", budget, destination, departureDate, transport);

        // Fetch all tours and destinations
        List<Tour> tours = tourRepository.findAll();
        List<Destination> destinations = destinationRepository.findAll();
        model.addAttribute("destinations", destinations);

        // Validate destination
        Destination selectedDestination = destinations.stream()
                .filter(d -> d.getMeta().equalsIgnoreCase(destination))
                .findFirst()
                .orElse(null);

        if (selectedDestination == null) {
            model.addAttribute("tours", List.of());
            model.addAttribute("destination", null);
            return "tours";
        }

        // Filter by destination
        tours = tours.stream()
                .filter(tour -> tour.getDestination() != null &&
                        tour.getDestination().getMeta().equalsIgnoreCase(destination))
                .collect(Collectors.toList());
        logger.debug("Tours after destination filter: {}", tours.size());

        // Filter by budget
        if (budget != null && !budget.isEmpty()) {
            tours = tours.stream()
                    .filter(tour -> {
                        BigDecimal price = tour.getChiPhi();
                        if (price == null) return false;
                        switch (budget) {
                            case "under2":
                                return price.compareTo(BigDecimal.valueOf(2_000_000)) < 0;
                            case "2to5":
                                return price.compareTo(BigDecimal.valueOf(2_000_000)) >= 0 &&
                                        price.compareTo(BigDecimal.valueOf(5_000_000)) <= 0;
                            case "over5":
                                return price.compareTo(BigDecimal.valueOf(5_000_000)) > 0;
                            default:
                                return true;
                        }
                    })
                    .collect(Collectors.toList());
            logger.debug("Tours after budget filter: {}", tours.size());
        }

        // Filter by transport
        if (transport != null && !transport.isEmpty()) {
            tours = tours.stream()
                    .filter(tour -> {
                        if (tour.getPhuongTien() == null) return false;
                        String tourPhuongTien = tour.getPhuongTien();
                        return tourPhuongTien.equalsIgnoreCase(transport) ||
                                ("Ô tô".equalsIgnoreCase(transport) && "Ô tô".equalsIgnoreCase(tourPhuongTien)) ||
                                ("Tàu hỏa".equalsIgnoreCase(transport) && "Tàu hỏa".equalsIgnoreCase(tourPhuongTien)) ||
                                ("Máy bay".equalsIgnoreCase(transport) && "Máy bay".equalsIgnoreCase(tourPhuongTien));
                    })
                    .collect(Collectors.toList());
            logger.debug("Tours after transport filter: {}", tours.size());
        }

        // Filter by departure date
        if (departureDate != null && !departureDate.isEmpty()) {
            try {
                LocalDate dateFilter = LocalDate.parse(departureDate);
                tours = tours.stream()
                        .filter(tour -> {
                            if (tour.getNgayKhoiHanh() == null) return false;
                            return tour.getNgayKhoiHanh().equals(dateFilter);
                        })
                        .collect(Collectors.toList());
                logger.debug("Tours after date filter: {}", tours.size());
            } catch (DateTimeParseException e) {
                logger.error("Invalid departure date format: {}", departureDate);
            }
        }

        // Add attributes to model
        model.addAttribute("tours", tours);
        model.addAttribute("destination", selectedDestination);
        model.addAttribute("selectedBudget", budget);
        model.addAttribute("selectedTransport", transport);
        model.addAttribute("selectedDate", departureDate != null && !departureDate.isEmpty() ? departureDate : null);

        // Set default image based on destination
        String defaultImage;
        switch (destination.toLowerCase()) {
            case "hanoi":
                defaultImage = "/images/hanoi-pageding.jpg";
                break;
            case "hagiang":
                defaultImage = "/images/hagiang-pageding.jpg";
                break;
            case "sapa":
                defaultImage = "/images/sapa-pageding.jpg";
                break;
            case "danang":
                defaultImage = "/images/danang-pageding.jpg";
                break;
            case "nhatrang":
                defaultImage = "/images/nhatrang-pageding.jpg";
                break;
            case "lamdong":
                defaultImage = "/images/lamdong-pageding.jpg";
                break;
            case "hcm":
                defaultImage = "/images/hcm-pageding.jpg";
                break;
            case "vungtau":
                defaultImage = "/images/vungtau-pageding.jpg";
                break;
            case "phuquoc":
                defaultImage = "/images/phuquoc-pageding.jpg";
                break;
            default:
                defaultImage = "/images/default-pageding.jpg";
        }
        model.addAttribute("defaultImage", defaultImage);

        return "tours";
    }

    @GetMapping("/{destination}/{id}")
    public String getTourDetail(
            @PathVariable String destination,
            @PathVariable Long id,
            Model model) {
        // Find tour by ID
        Optional<Tour> tour = tourService.getToursById(id);
        if (tour.isEmpty()) {
            logger.warn("Tour with ID {} not found", id);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tour không tồn tại");
        }

        // Validate destination
        Tour selectedTour = tour.get();
        if (selectedTour.getDestination() == null ||
                !selectedTour.getDestination().getMeta().equalsIgnoreCase(destination)) {
            logger.warn("Tour with ID {} does not belong to destination: {}", id, destination);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tour không thuộc điểm đến này");
        }

        // Get related tours
        List<Tour> relatedTours = tourService.getRelatedTours(id)
                .stream()
                .filter(relatedTour -> relatedTour.getDestination() != null &&
                        relatedTour.getDestination().getMeta().equalsIgnoreCase(destination))
                .toList();

        // Get tour details and itineraries
        TourDetail tourDetail = tourService.getTourDetailByTourId(id);
        List<TourItinerary> tourItineraries = tourService.getTourItinerariesByTourId(id);

        // Add to model
        model.addAttribute("tour", selectedTour);
        model.addAttribute("relatedTours", relatedTours);
        model.addAttribute("destination", selectedTour.getDestination());
        model.addAttribute("detail", tourDetail);
        model.addAttribute("itineraries", tourItineraries);

        return "tours-detail";
    }

    @GetMapping("/tour-detail/{maTour}")
    public String showTourDetail(@PathVariable String maTour, Model model) {
        List<Tour> tours = tourService.getTourByMaTour(maTour);
        if (tours == null || tours.isEmpty()) {
            logger.warn("Tour with maTour {} not found", maTour);
            return "redirect:/tours";
        }
        model.addAttribute("tour", tours.get(0));
        return "tour-detail";
    }

    @GetMapping("/search")
    public String searchTours(
            @RequestParam(value = "destination", required = false) String destination,
            @RequestParam(value = "departureDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate departureDate,
            @RequestParam(value = "returnDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate returnDate,
            @RequestParam(value = "budget", required = false) String budget,
            Model model) {

        logger.debug("Search request: destination={}, departureDate={}, returnDate={}, budget={}",
                destination, departureDate, returnDate, budget);

        // Convert empty strings to null
        if (destination != null && destination.trim().isEmpty()) {
            destination = null;
        }
        if (budget != null && budget.trim().isEmpty()) {
            budget = null;
        }

        // Check if at least one criterion is provided
        boolean hasCriteria = destination != null || departureDate != null || returnDate != null || budget != null;
        if (!hasCriteria) {
            model.addAttribute("error", "Vui lòng cung cấp ít nhất một tiêu chí tìm kiếm (điểm đến, ngày khởi hành, ngày kết thúc, hoặc ngân sách).");
            model.addAttribute("tours", new ArrayList<>());
            return "search-results";
        }

        // Fetch all destinations
        List<Destination> destinations = destinationService.findAll();
        model.addAttribute("destinations", destinations);

        // Validate destination
        String finalDestination = destination;
        boolean destinationExists = destination != null && destinations.stream()
                .anyMatch(dest -> dest.getMeta().equalsIgnoreCase(finalDestination));

        if (destination != null && !destinationExists) {
            String validDestinations = destinations.stream()
                    .map(Destination::getName)
                    .collect(Collectors.joining(", "));
            logger.warn("Destination not found: {}. Available destinations: {}", destination, validDestinations);
            model.addAttribute("error", "Điểm đến không tồn tại. Vui lòng chọn một điểm đến khác. Các điểm đến hợp lệ: " + validDestinations);
            model.addAttribute("tours", new ArrayList<>());
            return "search-results";
        }

        // Parse budget
        BigDecimal budgetValue = null;
        if (budget != null) {
            try {
                budgetValue = new BigDecimal(budget);
            } catch (NumberFormatException e) {
                logger.error("Invalid budget format: {}", budget, e);
                model.addAttribute("error", "Ngân sách không hợp lệ.");
                model.addAttribute("tours", new ArrayList<>());
                return "search-results";
            }
        }

        // Search tours
        List<Tour> tours = tourRepository.findToursByCriteria(destination, departureDate, returnDate, budgetValue);

        if (tours.isEmpty()) {
            List<String> availableDestinations = destinations.stream()
                    .map(Destination::getName)
                    .collect(Collectors.toList());
            List<LocalDate> availableDates = tourRepository.findAll().stream()
                    .map(Tour::getNgayKhoiHanh)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            logger.info("No tours found for criteria: destination={}, departureDate={}, returnDate={}, budget={}",
                    destination, departureDate, returnDate, budget);
            String suggestion = "Không tìm thấy tour phù hợp với tiêu chí đã chọn. ";
            if (destination != null && destinationExists) {
                List<LocalDate> datesForDestination = tourRepository.findAll().stream()
                        .filter(t -> t.getDestination() != null && t.getDestination().getMeta().equalsIgnoreCase(finalDestination))
                        .map(Tour::getNgayKhoiHanh)
                        .filter(Objects::nonNull)
                        .distinct()
                        .collect(Collectors.toList());
                if (!datesForDestination.isEmpty()) {
                    suggestion += "Các ngày khởi hành có sẵn cho " + destination + ": " + datesForDestination + ". ";
                }
            }
            suggestion += "Các điểm đến có sẵn: " + availableDestinations + ". Các ngày khởi hành có sẵn: " + availableDates;
            model.addAttribute("error", suggestion);
        } else {
            logger.info("Found {} tours.", tours.size());
        }

        // Add attributes to model
        model.addAttribute("tours", tours);
        model.addAttribute("destination", destination);
        model.addAttribute("departureDate", departureDate);
        model.addAttribute("returnDate", returnDate);
        model.addAttribute("budget", budget);

        return "search-results";
    }

    @PostMapping("/save")
    public String saveTour(
            @ModelAttribute Tour tour,
            @RequestParam("imageFiles") List<MultipartFile> imageFiles) throws IOException {
        tourService.saveTour(tour, imageFiles);
        return "redirect:/tours";
    }

    @GetMapping("/calendar/tour")
    public String showTourDetails(
            @RequestParam LocalDate departureDate,
            Model model) {
        List<Tour> tours = tourRepository.findByNgayKhoiHanh(departureDate);

        if (tours.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không có tour nào khởi hành vào ngày này");
        }

        model.addAttribute("departureDate", departureDate);
        model.addAttribute("tours", tours);
        model.addAttribute("selectedTour", tours.get(0));

        return "fragments/tour-detail-snippet :: tourInfo";
    }

    @GetMapping("/api/available-dates-detailed")
    @ResponseBody
    public Map<String, Object> getAvailableDatesDetailed(
            @RequestParam Long tourId,
            @RequestParam(required = false) String month) {
        YearMonth yearMonth;
        try {
            yearMonth = (month != null && !month.isEmpty())
                    ? YearMonth.parse(month)
                    : YearMonth.now();
        } catch (Exception e) {
            yearMonth = YearMonth.now();
        }

        LocalDate firstDay = yearMonth.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate lastDay = yearMonth.atEndOfMonth().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        List<Tour> tours = tourRepository.findByNgayKhoiHanhBetween(firstDay, lastDay)
                .stream()
                .filter(t -> t.getId().equals(tourId))
                .toList();

        List<Map<String, Object>> dates = tours.stream().map(tour -> {
            Map<String, Object> map = new HashMap<>();
            map.put("date", tour.getNgayKhoiHanh().toString());
            map.put("price", tour.getChiPhi());
            map.put("tenTour", tour.getTenTour());
            return map;
        }).collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("dates", dates);
        return response;
    }
}