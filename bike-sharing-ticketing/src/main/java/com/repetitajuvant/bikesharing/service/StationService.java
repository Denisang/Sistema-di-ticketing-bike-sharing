package com.repetitajuvant.bikesharing.service;

import com.repetitajuvant.bikesharing.model.Station;
import com.repetitajuvant.bikesharing.repository.StationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StationService {

    @Autowired
    private StationRepository stationRepository;

    public List<Station> getAllStations() {
        return stationRepository.findAll();
    }

    public Station getStationById(Long id) {
        return stationRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Stazione non trovata con ID: " + id));
    }

    public List<Station> getActiveStations() {
        return stationRepository.findByActiveTrue();
    }

    public Station createStation(Station station) {
        return stationRepository.save(station);
    }

    public Station updateStation(Long id, Station stationDetails) {
        Station station = getStationById(id);
        
        if (stationDetails.getName() != null) {
            station.setName(stationDetails.getName());
        }
        if (stationDetails.getAddress() != null) {
            station.setAddress(stationDetails.getAddress());
        }
        if (stationDetails.getCapacity() != null) {
            station.setCapacity(stationDetails.getCapacity());
        }
        if (stationDetails.getActive() != null) {
            station.setActive(stationDetails.getActive());
        }
        
        return stationRepository.save(station);
    }

    public void deleteStation(Long id) {
        stationRepository.deleteById(id);
    }
}
