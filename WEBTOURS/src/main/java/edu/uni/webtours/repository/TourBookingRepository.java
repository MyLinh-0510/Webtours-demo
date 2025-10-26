package edu.uni.webtours.repository;

import edu.uni.webtours.models.TourBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface TourBookingRepository extends JpaRepository<TourBooking, Long> {
    @Query("SELECT tb.ngayKhoiHanh FROM TourBooking tb WHERE tb.tour.id = :tourId")
    List<Date> findBookedDatesByTourId(@Param("tourId") Integer tourId);
}