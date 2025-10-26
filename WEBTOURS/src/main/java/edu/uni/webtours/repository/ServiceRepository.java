package edu.uni.webtours.repository;

import edu.uni.webtours.models.Servicee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceRepository extends JpaRepository<Servicee, Integer> {

    @Query("SELECT s FROM Servicee s WHERE s.id <> :currentId")
    List<Servicee> findOtherServices(@Param("currentId") Integer currentId);

    @Query("SELECT DISTINCT s.name FROM Servicee s")
    List<String> findAllServiceTypes();
}