package edu.uni.webtours.repository;

import edu.uni.webtours.models.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DestinationRepository extends JpaRepository<Destination, Long> {
    List<Destination> findByMeta(String Meta);

    Destination findByName(String name);


}


