package edu.uni.webtours.service;

import edu.uni.webtours.models.Servicee;
import edu.uni.webtours.repository.ServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import edu.uni.webtours.models.Servicee;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ServiceService {

    @Autowired
    private ServiceRepository serviceRepository;

    public List<Servicee> getAllServices() {
        return serviceRepository.findAll();
    }

    public Optional<Servicee> getServiceById(Integer id) {
        return serviceRepository.findById(id);
    }

    public List<Servicee> getOtherServices(Integer currentServiceId) {
        return serviceRepository.findOtherServices(currentServiceId);
    }

    public List<String> getAllServiceTypes() {
        return serviceRepository.findAllServiceTypes();
    }

}