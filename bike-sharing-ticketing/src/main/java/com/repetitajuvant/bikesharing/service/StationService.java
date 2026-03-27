package com.repetitajuvant.bikesharing.service;

import com.repetitajuvant.bikesharing.model.Station;
import com.repetitajuvant.bikesharing.repository.StationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class StationService {

    @Autowired
    private StationRepository stationRepository;

    public List<Station> getAllStations() {
        log.info("Fetching all stations");
        List<Station> stations = stationRepository.findAll();
        log.info("Total stations fetched: {}", stations.size());
        return stations;
    }

    public Station getStationById(Long id) {
        log.info("Fetching station with id: {}", id);
        return stationRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Station not found with id: {}", id);
                    return new RuntimeException("Stazione non trovata con ID: " + id);
                });
    }

    public List<Station> getActiveStations() {
        log.info("Fetching active stations");
        return stationRepository.findByActiveTrue();
    }

    public Station createStation(Station station) {
        log.info("Creating new station with name: {}", station.getName());
        Station savedStation = stationRepository.save(station);
        log.info("Station created successfully with id: {}", savedStation.getId());
        return savedStation;
    }

    public Station updateStation(Long id, Station stationDetails) {
        log.info("Updating station with id: {}", id);

        Station station = getStationById(id);

        if (stationDetails.getName() != null) {
            log.info("Updating station name to: {}", stationDetails.getName());
            station.setName(stationDetails.getName());
        }
        if (stationDetails.getAddress() != null) {
            log.info("Updating station address");
            station.setAddress(stationDetails.getAddress());
        }
        if (stationDetails.getCapacity() != null) {
            log.info("Updating station capacity to: {}", stationDetails.getCapacity());
            station.setCapacity(stationDetails.getCapacity());
        }
        if (stationDetails.getActive() != null) {
            log.info("Updating station active status to: {}", stationDetails.getActive());
            station.setActive(stationDetails.getActive());
        }

        Station updatedStation = stationRepository.save(station);
        log.info("Station updated successfully with id: {}", updatedStation.getId());
        return updatedStation;
    }

    public void deleteStation(Long id) {
        log.info("Deleting station with id: {}", id);
        stationRepository.deleteById(id);
        log.info("Station deleted successfully with id: {}", id);
    }
}