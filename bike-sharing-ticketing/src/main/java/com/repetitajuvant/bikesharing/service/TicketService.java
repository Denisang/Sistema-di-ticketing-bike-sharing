package com.repetitajuvant.bikesharing.service;

import com.repetitajuvant.bikesharing.dto.*;
import com.repetitajuvant.bikesharing.model.*;
import com.repetitajuvant.bikesharing.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Duration;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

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
        Bike bike = bikeRepository.findById(request.getBikeId())
            .orElseThrow(() -> new RuntimeException("Bici non trovata con ID: " + request.getBikeId()));

        Ticket ticket = new Ticket();
        ticket.setBike(bike);
        ticket.setIssueType(request.getIssueType());
        ticket.setDescription(request.getDescription());
        ticket.setReportedBy(request.getReportedBy());
        ticket.setReportedAt(LocalDateTime.now());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setPriority(request.getPriority());

        // Metti la bici in manutenzione
        bike.setInMaintenance(true);
        bike.setAvailable(false);
        bikeRepository.save(bike);

        return ticketRepository.save(ticket);
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket non trovato con ID: " + id));
    }

    public List<Ticket> getTicketsByStatus(TicketStatus status) {
        return ticketRepository.findByStatus(status);
    }

    public List<Ticket> getOpenTicketsOrderedByPriority() {
        return ticketRepository.findOpenTicketsOrderedByPriority();
    }

    @Transactional
    public Ticket updateTicketStatus(Long ticketId, UpdateTicketStatusRequest request) {
        Ticket ticket = getTicketById(ticketId);
        
        TicketStatus oldStatus = ticket.getStatus();
        ticket.setStatus(request.getStatus());
        
        if (request.getTechnicianNotes() != null) {
            ticket.setTechnicianNotes(request.getTechnicianNotes());
        }

        // Aggiorna i timestamp in base allo stato
        switch (request.getStatus()) {
            case IN_PROGRESS:
                if (ticket.getStartedAt() == null) {
                    ticket.setStartedAt(LocalDateTime.now());
                }
                break;
            case COMPLETED:
                if (ticket.getCompletedAt() == null) {
                    ticket.setCompletedAt(LocalDateTime.now());
                }
                // Rimuovi la bici dalla manutenzione
                Bike bike = ticket.getBike();
                bike.setInMaintenance(false);
                bike.setAvailable(true);
                bike.setLastMaintenanceDate(LocalDateTime.now());
                bikeRepository.save(bike);
                break;
            case CANCELLED:
                // Rimuovi la bici dalla manutenzione
                Bike bikeCancelled = ticket.getBike();
                bikeCancelled.setInMaintenance(false);
                bikeCancelled.setAvailable(true);
                bikeRepository.save(bikeCancelled);
                break;
        }

        return ticketRepository.save(ticket);
    }

    @Transactional
    public AssignmentResponse assignTicketsToTechnicians() {
        List<Ticket> openTickets = getOpenTicketsOrderedByPriority();
        List<Technician> activeTechnicians = technicianRepository.findByActiveTrue();
        
        if (activeTechnicians.isEmpty()) {
            throw new RuntimeException("Nessun tecnico attivo disponibile");
        }

        LocalDateTime now = LocalDateTime.now();
        Map<Long, Integer> technicianWorkload = new HashMap<>();
        
        // Calcola il carico di lavoro corrente per ogni tecnico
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

        // Assegna i ticket in modo ottimizzato
        for (Ticket ticket : openTickets) {
            // Trova il tecnico con meno carico di lavoro che non ha raggiunto il massimo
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
                messages.add("Impossibile assegnare il ticket #" + ticket.getId() + 
                           ": tutti i tecnici hanno raggiunto il massimo giornaliero");
            }
        }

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
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDateTime startDate = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endDate = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        List<Ticket> monthTickets = ticketRepository.findByReportedAtBetween(startDate, endDate);

        MonthlyStatistics stats = new MonthlyStatistics();
        stats.setYear(year);
        stats.setMonth(month);
        stats.setTotalTickets(monthTickets.size());

        // Conta per stato
        stats.setOpenTickets(monthTickets.stream()
            .filter(t -> t.getStatus() == TicketStatus.OPEN).count());
        stats.setAssignedTickets(monthTickets.stream()
            .filter(t -> t.getStatus() == TicketStatus.ASSIGNED).count());
        stats.setInProgressTickets(monthTickets.stream()
            .filter(t -> t.getStatus() == TicketStatus.IN_PROGRESS).count());
        stats.setCompletedTickets(monthTickets.stream()
            .filter(t -> t.getStatus() == TicketStatus.COMPLETED).count());
        stats.setCancelledTickets(monthTickets.stream()
            .filter(t -> t.getStatus() == TicketStatus.CANCELLED).count());

        // Conta per tipo di problema
        Map<String, Long> byIssueType = monthTickets.stream()
            .collect(Collectors.groupingBy(
                t -> t.getIssueType().getDescription(),
                Collectors.counting()
            ));
        stats.setTicketsByIssueType(byIssueType);

        // Problema più comune
        stats.setMostCommonIssue(byIssueType.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("N/A"));

        // Conta per tecnico
        Map<String, Long> byTechnician = monthTickets.stream()
            .filter(t -> t.getAssignedTechnician() != null)
            .collect(Collectors.groupingBy(
                t -> t.getAssignedTechnician().getFirstName() + " " + 
                     t.getAssignedTechnician().getLastName(),
                Collectors.counting()
            ));
        stats.setTicketsByTechnician(byTechnician);

        // Tecnico più attivo
        stats.setMostActiveTechnician(byTechnician.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("N/A"));

        // Tempo medio di risoluzione
        List<Ticket> completedTickets = monthTickets.stream()
            .filter(t -> t.getStatus() == TicketStatus.COMPLETED && 
                        t.getReportedAt() != null && 
                        t.getCompletedAt() != null)
            .collect(Collectors.toList());

        if (!completedTickets.isEmpty()) {
            double avgMinutes = completedTickets.stream()
                .mapToLong(t -> Duration.between(
                    t.getReportedAt(), 
                    t.getCompletedAt()
                ).toMinutes())
                .average()
                .orElse(0.0);
            stats.setAverageResolutionTimeHours(avgMinutes / 60.0);
        }

        // Bici in manutenzione
        stats.setBikesInMaintenance(bikeRepository.countByInMaintenanceTrue());

        return stats;
    }
}
