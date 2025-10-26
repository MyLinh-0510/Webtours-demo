package edu.uni.webtours.repository;

import edu.uni.webtours.models.TourDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TourDetailRepository extends JpaRepository<TourDetail, Long> {
}