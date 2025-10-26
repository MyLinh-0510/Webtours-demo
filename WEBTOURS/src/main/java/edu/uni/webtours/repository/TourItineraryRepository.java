package edu.uni.webtours.repository;

import edu.uni.webtours.models.TourItinerary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TourItineraryRepository extends JpaRepository<TourItinerary, Long> {
}
