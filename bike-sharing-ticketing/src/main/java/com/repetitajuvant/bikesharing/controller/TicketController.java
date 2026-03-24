package com.repetitajuvant.bikesharing.controller;

import com.repetitajuvant.bikesharing.dto.*;
import com.repetitajuvant.bikesharing.model.Ticket;
import com.repetitajuvant.bikesharing.model.TicketStatus;
import com.repetitajuvant.bikesharing.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "*")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @PostMapping
    public ResponseEntity<Ticket> createTicket(@Valid @RequestBody CreateTicketRequest request) {
        Ticket ticket = ticketService.createTicket(request);
        return new ResponseEntity<>(ticket, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Ticket>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicketById(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getTicketById(id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Ticket>> getTicketsByStatus(@PathVariable TicketStatus status) {
        return ResponseEntity.ok(ticketService.getTicketsByStatus(status));
    }

    @GetMapping("/open-priority")
    public ResponseEntity<List<Ticket>> getOpenTicketsOrderedByPriority() {
        return ResponseEntity.ok(ticketService.getOpenTicketsOrderedByPriority());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Ticket> updateTicketStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketStatusRequest request) {
        Ticket ticket = ticketService.updateTicketStatus(id, request);
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/assign-technicians")
    public ResponseEntity<AssignmentResponse> assignTicketsToTechnicians() {
        AssignmentResponse response = ticketService.assignTicketsToTechnicians();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics/{year}/{month}")
    public ResponseEntity<MonthlyStatistics> getMonthlyStatistics(
            @PathVariable int year,
            @PathVariable int month) {
        MonthlyStatistics stats = ticketService.getMonthlyStatistics(year, month);
        return ResponseEntity.ok(stats);
    }
}
