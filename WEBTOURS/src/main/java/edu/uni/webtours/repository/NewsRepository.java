package edu.uni.webtours.repository;

import edu.uni.webtours.models.New;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NewsRepository extends JpaRepository<New, Long> {
    List<New> findByIdNot(Long id); // Lấy tất cả tin ngoại trừ tin chính
}

