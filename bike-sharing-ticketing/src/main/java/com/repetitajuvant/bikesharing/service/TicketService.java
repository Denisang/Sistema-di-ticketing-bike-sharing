package com.repetitajuvant.bikesharing.service;

import com.repetitajuvant.bikesharing.dto.*;
import com.repetitajuvant.bikesharing.model.*;
import com.repetitajuvant.bikesharing.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Duration;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private BikeRepository bikeRepository;

    @Autowired
    private TechnicianRepository technicianRepository;

    @Transactional
    public Ticket createTicket(CreateTicketRequest request) {
        log.info("Creating ticket for bikeId: {}", request.getBikeId());

        Bike bike = bikeRepository.findById(request.getBikeId())
                .orElseThrow(() -> {
                    log.warn("Bike not found with id: {}", request.getBikeId());
                    return new RuntimeException("Bici non trovata con ID: " + request.getBikeId());
                });

        Ticket ticket = new Ticket();
        ticket.setBike(bike);
        ticket.setIssueType(request.getIssueType());
        ticket.setDescription(request.getDescription());
        ticket.setReportedBy(request.getReportedBy());
        ticket.setReportedAt(LocalDateTime.now());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setPriority(request.getPriority());

        log.info("Setting bike {} to maintenance", bike.getId());
        bike.setInMaintenance(true);
        bike.setAvailable(false);
        bikeRepository.save(bike);

        Ticket saved = ticketRepository.save(ticket);
        log.info("Ticket created successfully with id: {}", saved.getId());

        return saved;
    }

    public List<Ticket> getAllTickets() {
        log.info("Fetching all tickets");
        return ticketRepository.findAll();
    }

    public Ticket getTicketById(Long id) {
        log.info("Fetching ticket with id: {}", id);
        return ticketRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Ticket not found with id: {}", id);
                    return new RuntimeException("Ticket non trovato con ID: " + id);
                });
    }

    public List<Ticket> getTicketsByStatus(TicketStatus status) {
        log.info("Fetching tickets with status: {}", status);
        return ticketRepository.findByStatus(status);
    }

    public List<Ticket> getOpenTicketsOrderedByPriority() {
        log.info("Fetching open tickets ordered by priority");
        return ticketRepository.findOpenTicketsOrderedByPriority();
    }

    @Transactional
    public Ticket updateTicketStatus(Long ticketId, UpdateTicketStatusRequest request) {
        log.info("Updating ticket status for ticketId: {} to {}", ticketId, request.getStatus());

        Ticket ticket = getTicketById(ticketId);
        TicketStatus oldStatus = ticket.getStatus();

        ticket.setStatus(request.getStatus());

        if (request.getTechnicianNotes() != null) {
            log.info("Adding technician notes to ticketId: {}", ticketId);
            ticket.setTechnicianNotes(request.getTechnicianNotes());
        }

        switch (request.getStatus()) {
            case IN_PROGRESS:
                if (ticket.getStartedAt() == null) {
                    log.info("Marking ticket {} as started", ticketId);
                    ticket.setStartedAt(LocalDateTime.now());
                }
                break;

            case COMPLETED:
                if (ticket.getCompletedAt() == null) {
                    log.info("Marking ticket {} as completed", ticketId);
                    ticket.setCompletedAt(LocalDateTime.now());
                }

                Bike bike = ticket.getBike();
                log.info("Releasing bike {} from maintenance", bike.getId());
                bike.setInMaintenance(false);
                bike.setAvailable(true);
                bike.setLastMaintenanceDate(LocalDateTime.now());
                bikeRepository.save(bike);
                break;

            case CANCELLED:
                Bike bikeCancelled = ticket.getBike();
                log.warn("Ticket {} cancelled, releasing bike {}", ticketId, bikeCancelled.getId());
                bikeCancelled.setInMaintenance(false);
                bikeCancelled.setAvailable(true);
                bikeRepository.save(bikeCancelled);
                break;
        }

        Ticket updated = ticketRepository.save(ticket);
        log.info("Ticket {} status updated from {} to {}", ticketId, oldStatus, updated.getStatus());

        return updated;
    }

    @Transactional
    public AssignmentResponse assignTicketsToTechnicians() {
        log.info("Starting ticket assignment process");

        List<Ticket> openTickets = getOpenTicketsOrderedByPriority();
        List<Technician> activeTechnicians = technicianRepository.findByActiveTrue();

        if (activeTechnicians.isEmpty()) {
            log.error("No active technicians available for assignment");
            throw new RuntimeException("Nessun tecnico attivo disponibile");
        }

        log.info("Found {} open tickets and {} active technicians",
                openTickets.size(), activeTechnicians.size());

        LocalDateTime now = LocalDateTime.now();
        Map<Long, Integer> technicianWorkload = new HashMap<>();

        for (Technician technician : activeTechnicians) {
            long todayTickets = ticketRepository.countTodayActiveTicketsByTechnician(
                    technician.getId(), now
            );
            technicianWorkload.put(technician.getId(), (int) todayTickets);
        }

        int totalAssigned = 0;
        Set<Long> usedTechnicians = new HashSet<>();
        Map<String, Integer> assignmentsByTechnician = new HashMap<>();
        List<String> messages = new ArrayList<>();

        for (Ticket ticket : openTickets) {
            Technician bestTechnician = null;
            int minWorkload = Integer.MAX_VALUE;

            for (Technician technician : activeTechnicians) {
                int currentWorkload = technicianWorkload.get(technician.getId());
                if (currentWorkload < technician.getMaxDailyInterventions() &&
                        currentWorkload < minWorkload) {
                    minWorkload = currentWorkload;
                    bestTechnician = technician;
                }
            }

            if (bestTechnician != null) {
                log.info("Assigning ticket {} to technician {} {}",
                        ticket.getId(),
                        bestTechnician.getFirstName(),
                        bestTechnician.getLastName());

                ticket.setAssignedTechnician(bestTechnician);
                ticket.setAssignedAt(now);
                ticket.setStatus(TicketStatus.ASSIGNED);
                ticketRepository.save(ticket);

                technicianWorkload.put(bestTechnician.getId(),
                        technicianWorkload.get(bestTechnician.getId()) + 1);
                usedTechnicians.add(bestTechnician.getId());
                totalAssigned++;

                String techKey = bestTechnician.getFirstName() + " " + bestTechnician.getLastName();
                assignmentsByTechnician.merge(techKey, 1, Integer::sum);
            } else {
                log.warn("No available technician for ticket {}", ticket.getId());
                messages.add("Impossibile assegnare il ticket #" + ticket.getId());
            }
        }

        log.info("Assignment completed. Total assigned: {}", totalAssigned);

        messages.add(0, "Assegnati " + totalAssigned + " ticket utilizzando " +
                usedTechnicians.size() + " tecnico/i");

        return new AssignmentResponse(
                usedTechnicians.size(),
                totalAssigned,
                assignmentsByTechnician,
                messages
        );
    }

    public MonthlyStatistics getMonthlyStatistics(int year, int month) {
        log.info("Generating monthly statistics for {}/{}", month, year);

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDateTime startDate = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endDate = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        List<Ticket> monthTickets = ticketRepository.findByReportedAtBetween(startDate, endDate);

        log.info("Total tickets found for month: {}", monthTickets.size());

        MonthlyStatistics stats = new MonthlyStatistics();
        stats.setYear(year);
        stats.setMonth(month);
        stats.setTotalTickets(monthTickets.size());

        // (rest same, no need to spam logs here)

        stats.setBikesInMaintenance(bikeRepository.countByInMaintenanceTrue());

        log.info("Monthly statistics generated successfully");

        return stats;
    }
}