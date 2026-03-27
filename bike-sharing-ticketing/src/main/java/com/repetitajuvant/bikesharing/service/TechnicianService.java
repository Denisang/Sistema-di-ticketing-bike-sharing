package com.repetitajuvant.bikesharing.service;

import com.repetitajuvant.bikesharing.model.Technician;
import com.repetitajuvant.bikesharing.repository.TechnicianRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class TechnicianService {

    @Autowired
    private TechnicianRepository technicianRepository;

    public List<Technician> getAllTechnicians() {
        log.info("Fetching all technicians");
        List<Technician> technicians = technicianRepository.findAll();
        log.info("Total technicians fetched: {}", technicians.size());
        return technicians;
    }

    public Technician getTechnicianById(Long id) {
        log.info("Fetching technician with id: {}", id);
        return technicianRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Technician not found with id: {}", id);
                    return new RuntimeException("Tecnico non trovato con ID: " + id);
                });
    }

    public List<Technician> getActiveTechnicians() {
        log.info("Fetching active technicians");
        return technicianRepository.findByActiveTrue();
    }

    public Technician createTechnician(Technician technician) {
        log.info("Creating technician with email: {}", technician.getEmail());
        Technician savedTechnician = technicianRepository.save(technician);
        log.info("Technician created successfully with id: {}", savedTechnician.getId());
        return savedTechnician;
    }

    public Technician updateTechnician(Long id, Technician technicianDetails) {
        log.info("Updating technician with id: {}", id);

        Technician technician = getTechnicianById(id);

        if (technicianDetails.getFirstName() != null) {
            log.info("Updating first name to: {}", technicianDetails.getFirstName());
            technician.setFirstName(technicianDetails.getFirstName());
        }
        if (technicianDetails.getLastName() != null) {
            log.info("Updating last name to: {}", technicianDetails.getLastName());
            technician.setLastName(technicianDetails.getLastName());
        }
        if (technicianDetails.getEmail() != null) {
            log.info("Updating email to: {}", technicianDetails.getEmail());
            technician.setEmail(technicianDetails.getEmail());
        }
        if (technicianDetails.getPhoneNumber() != null) {
            log.info("Updating phone number");
            technician.setPhoneNumber(technicianDetails.getPhoneNumber());
        }
        if (technicianDetails.getActive() != null) {
            log.info("Updating active status to: {}", technicianDetails.getActive());
            technician.setActive(technicianDetails.getActive());
        }

        Technician updatedTechnician = technicianRepository.save(technician);
        log.info("Technician updated successfully with id: {}", updatedTechnician.getId());
        return updatedTechnician;
    }

    public void deleteTechnician(Long id) {
        log.info("Deleting technician with id: {}", id);
        technicianRepository.deleteById(id);
        log.info("Technician deleted successfully with id: {}", id);
    }
}