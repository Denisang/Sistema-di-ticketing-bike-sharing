package com.repetitajuvant.bikesharing.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(optional = false)
    @JoinColumn(name = "bike_id", nullable = false)
    private Bike bike;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IssueType issueType;
    
    @Column(nullable = false, length = 1000)
    private String description;
    
    @Column(nullable = false)
    private String reportedBy;
    
    @Column(nullable = false)
    private LocalDateTime reportedAt;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status = TicketStatus.OPEN;
    
    @ManyToOne
    @JoinColumn(name = "assigned_technician_id")
    private Technician assignedTechnician;
    
    @Column
    private LocalDateTime assignedAt;
    
    @Column
    private LocalDateTime startedAt;
    
    @Column
    private LocalDateTime completedAt;
    
    @Column(length = 2000)
    private String technicianNotes;
    
    @Column(nullable = false)
    private Integer priority = 1; // 1 = bassa, 2 = media, 3 = alta
}
