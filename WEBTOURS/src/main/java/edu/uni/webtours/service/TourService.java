package edu.uni.webtours.service;

import edu.uni.webtours.models.Tour;
import edu.uni.webtours.models.TourDetail;
import edu.uni.webtours.models.TourImage;
import edu.uni.webtours.models.TourItinerary;
import edu.uni.webtours.repository.TourDetailRepository;
import edu.uni.webtours.repository.TourItineraryRepository;
import edu.uni.webtours.repository.TourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TourService {

    @Autowired
    private TourRepository tourRepository;

    @Autowired
    private TourDetailRepository detailRepository;

    @Autowired
    private TourItineraryRepository itineraryRepository;

    public List<Tour> getToursByDiemDen(String diemDen) {
        return tourRepository.findByDiemDen(diemDen);
    }

    public Optional<Tour> getToursById(Long id) {
        return tourRepository.findById(id);
    }

    public List<Tour> getTourByMaTour(String maTour) {
        return tourRepository.findByMaTour(maTour);
    }
    public List<Tour> getRelatedTours(Long mainTourId) {
        return tourRepository.findByIdNot(mainTourId);
    }

    public Tour saveTour(Tour tour, List<MultipartFile> imageFiles) throws IOException {
        // Lưu tour trước
        Tour savedTour = tourRepository.save(tour);

        // Xử lý và lưu các ảnh
        List<TourImage> tourImages = new ArrayList<>();
        for (int i = 0; i < imageFiles.size(); i++) {
            MultipartFile file = imageFiles.get(i);
            if (!file.isEmpty()) {
                String fileName = saveImageFile(file);
                TourImage tourImage = new TourImage();
                tourImage.setImagePath(fileName);
                tourImage.setTour(savedTour);
                tourImage.setMainImage(i == 0);
                tourImages.add(tourImage);
            }
        }

        // Gán danh sách ảnh cho tour và lưu lại
        savedTour.setImages(tourImages);
        return tourRepository.save(savedTour);
    }

    private String saveImageFile(MultipartFile file) throws IOException {
        // TODO: Triển khai logic lưu file (ví dụ: lưu vào thư mục hoặc dịch vụ đám mây)
        // Trả về đường dẫn hoặc URL của file
        return "path/to/saved/image.jpg";
    }

    public TourDetail getTourDetailByTourId(Long tourId) {
        return detailRepository.findAll().stream()
                .filter(detail -> detail.getTour() != null && detail.getTour().getId().equals(tourId))
                .findFirst()
                .orElse(null);
    }

    public List<TourItinerary> getTourItinerariesByTourId(Long tourId) {
        return itineraryRepository.findAll().stream()
                .filter(itinerary -> itinerary.getTour() != null && itinerary.getTour().getId().equals(tourId))
                .collect(Collectors.toList());
    }



}