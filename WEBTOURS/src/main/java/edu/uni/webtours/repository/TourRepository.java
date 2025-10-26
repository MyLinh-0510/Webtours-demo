package edu.uni.webtours.repository;

import edu.uni.webtours.models.Destination;
import edu.uni.webtours.models.Tour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TourRepository extends JpaRepository<Tour, Long> {
    List<Tour> findByDiemDen(String diemDen);

    List<Tour> findByIdNot(Long id); // Lấy tất cả tin ngoại trừ tin chính


    @Query("SELECT d FROM Destination d")
    List<Destination> findAllDestinations();

    @Query("SELECT t.ngayKhoiHanh FROM Tour t WHERE t.id = :tourId")
    LocalDate findNgayKhoiHanhLocalDateByTourId(@Param("tourId") Long tourId);

    List<Tour> findByNgayKhoiHanhBetween(LocalDate start, LocalDate end);

    List<Tour> findByNgayKhoiHanh(LocalDate departureDate);

    List<Tour> getToursByDiemDen(String diemDen);

    List<Tour> getTourByMaTour(String maTour);

    List<Tour> findByMaTour(String maTour);

    @Query("SELECT t FROM Tour t WHERE " +
            "(:destination IS NULL OR t.destination.meta = :destination) " +
            "AND (:departureDate IS NULL OR t.ngayKhoiHanh = :departureDate) " +
            "AND (:returnDate IS NULL OR t.ngayKetThuc = :returnDate) " +
            "AND (:budget IS NULL OR t.chiPhi <= :budget)")
    List<Tour> findToursByCriteria(
            @Param("destination") String destination,
            @Param("departureDate") LocalDate departureDate,
            @Param("returnDate") LocalDate returnDate,
            @Param("budget") BigDecimal budget);
}