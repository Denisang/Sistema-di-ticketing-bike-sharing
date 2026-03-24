package com.repetitajuvant.bikesharing.service;

import com.repetitajuvant.bikesharing.model.Bike;
import com.repetitajuvant.bikesharing.repository.BikeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BikeService {

    @Autowired
    private BikeRepository bikeRepository;

    public List<Bike> getAllBikes() {
        return bikeRepository.findAll();
    }

    public Bike getBikeById(Long id) {
        return bikeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Bici non trovata con ID: " + id));
    }

    public Bike getBikeByCode(String bikeCode) {
        return bikeRepository.findByBikeCode(bikeCode)
            .orElseThrow(() -> new RuntimeException("Bici non trovata con codice: " + bikeCode));
    }

    public List<Bike> getAvailableBikes() {
        return bikeRepository.findByAvailableTrue();
    }

    public List<Bike> getBikesInMaintenance() {
        return bikeRepository.findByInMaintenanceTrue();
    }

    public Bike createBike(Bike bike) {
        return bikeRepository.save(bike);
    }

    public Bike updateBike(Long id, Bike bikeDetails) {
        Bike bike = getBikeById(id);
        
        if (bikeDetails.getBikeCode() != null) {
            bike.setBikeCode(bikeDetails.getBikeCode());
        }
        if (bikeDetails.getCurrentStation() != null) {
            bike.setCurrentStation(bikeDetails.getCurrentStation());
        }
        if (bikeDetails.getAvailable() != null) {
            bike.setAvailable(bikeDetails.getAvailable());
        }
        
        return bikeRepository.save(bike);
    }

    public void deleteBike(Long id) {
        bikeRepository.deleteById(id);
    }
}
