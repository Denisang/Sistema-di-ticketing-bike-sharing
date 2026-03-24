package com.repetitajuvant.bikesharing.repository;

import com.repetitajuvant.bikesharing.model.Technician;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TechnicianRepository extends JpaRepository<Technician, Long> {
    
    Optional<Technician> findByEmployeeCode(String employeeCode);
    
    List<Technician> findByActiveTrue();
    
    Optional<Technician> findByEmail(String email);
}
