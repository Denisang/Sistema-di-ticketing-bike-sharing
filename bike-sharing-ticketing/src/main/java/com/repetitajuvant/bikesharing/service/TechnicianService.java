package com.repetitajuvant.bikesharing.service;

import com.repetitajuvant.bikesharing.model.Technician;
import com.repetitajuvant.bikesharing.repository.TechnicianRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TechnicianService {

    @Autowired
    private TechnicianRepository technicianRepository;

    public List<Technician> getAllTechnicians() {
        return technicianRepository.findAll();
    }

    public Technician getTechnicianById(Long id) {
        return technicianRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Tecnico non trovato con ID: " + id));
    }

    public List<Technician> getActiveTechnicians() {
        return technicianRepository.findByActiveTrue();
    }

    public Technician createTechnician(Technician technician) {
        return technicianRepository.save(technician);
    }

    public Technician updateTechnician(Long id, Technician technicianDetails) {
        Technician technician = getTechnicianById(id);
        
        if (technicianDetails.getFirstName() != null) {
            technician.setFirstName(technicianDetails.getFirstName());
        }
        if (technicianDetails.getLastName() != null) {
            technician.setLastName(technicianDetails.getLastName());
        }
        if (technicianDetails.getEmail() != null) {
            technician.setEmail(technicianDetails.getEmail());
        }
        if (technicianDetails.getPhoneNumber() != null) {
            technician.setPhoneNumber(technicianDetails.getPhoneNumber());
        }
        if (technicianDetails.getActive() != null) {
            technician.setActive(technicianDetails.getActive());
        }
        
        return technicianRepository.save(technician);
    }

    public void deleteTechnician(Long id) {
        technicianRepository.deleteById(id);
    }
}
