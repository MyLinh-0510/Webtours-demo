package edu.uni.webtours.service;

import edu.uni.webtours.models.Destination;
import edu.uni.webtours.repository.DestinationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DestinationService {
    @Autowired
    private DestinationRepository destinationRepository;

    public List<Destination> findByMeta(String meta) {

        return destinationRepository.findByMeta(meta);
    }

    public Destination getDestinationByName(String name) {

        return destinationRepository.findByName(name);
    }

    public List<Destination> findAll() {
        return destinationRepository.findAll();
    }
}


