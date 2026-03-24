package com.repetitajuvant.bikesharing.repository;

import com.repetitajuvant.bikesharing.model.Bike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BikeRepository extends JpaRepository<Bike, Long> {
    
    Optional<Bike> findByBikeCode(String bikeCode);
    
    List<Bike> findByAvailableTrue();
    
    List<Bike> findByInMaintenanceTrue();
    
    List<Bike> findByCurrentStationId(Long stationId);
    
    long countByInMaintenanceTrue();
}
