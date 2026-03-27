package com.repetitajuvant.bikesharing.service;

import com.repetitajuvant.bikesharing.model.Bike;
import com.repetitajuvant.bikesharing.repository.BikeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class BikeService {

    @Autowired
    private BikeRepository bikeRepository;

    public List<Bike> getAllBikes() {
        log.info("Fetching all bikes");
        List<Bike> bikes = bikeRepository.findAll();
        log.info("Total bikes fetched: {}", bikes.size());
        return bikes;
    }

    public Bike getBikeById(Long id) {
        log.info("Fetching bike with id: {}", id);
        return bikeRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Bike not found with id: {}", id);
                    return new RuntimeException("Bici non trovata con ID: " + id);
                });
    }

    public Bike getBikeByCode(String bikeCode) {
        log.info("Fetching bike with code: {}", bikeCode);
        return bikeRepository.findByBikeCode(bikeCode)
                .orElseThrow(() -> {
                    log.warn("Bike not found with code: {}", bikeCode);
                    return new RuntimeException("Bici non trovata con codice: " + bikeCode);
                });
    }

    public List<Bike> getAvailableBikes() {
        log.info("Fetching available bikes");
        return bikeRepository.findByAvailableTrue();
    }

    public List<Bike> getBikesInMaintenance() {
        log.info("Fetching bikes in maintenance");
        return bikeRepository.findByInMaintenanceTrue();
    }

    public Bike createBike(Bike bike) {
        log.info("Creating new bike with code: {}", bike.getBikeCode());
        Bike savedBike = bikeRepository.save(bike);
        log.info("Bike created successfully with id: {}", savedBike.getId());
        return savedBike;
    }

    public Bike updateBike(Long id, Bike bikeDetails) {
        log.info("Updating bike with id: {}", id);

        Bike bike = getBikeById(id);

        if (bikeDetails.getBikeCode() != null) {
            log.info("Updating bikeCode to: {}", bikeDetails.getBikeCode());
            bike.setBikeCode(bikeDetails.getBikeCode());
        }
        if (bikeDetails.getCurrentStation() != null) {
            log.info("Updating current station");
            bike.setCurrentStation(bikeDetails.getCurrentStation());
        }
        if (bikeDetails.getAvailable() != null) {
            log.info("Updating availability to: {}", bikeDetails.getAvailable());
            bike.setAvailable(bikeDetails.getAvailable());
        }

        Bike updatedBike = bikeRepository.save(bike);
        log.info("Bike updated successfully with id: {}", updatedBike.getId());
        return updatedBike;
    }

    public void deleteBike(Long id) {
        log.info("Deleting bike with id: {}", id);
        bikeRepository.deleteById(id);
        log.info("Bike deleted successfully with id: {}", id);
    }
}