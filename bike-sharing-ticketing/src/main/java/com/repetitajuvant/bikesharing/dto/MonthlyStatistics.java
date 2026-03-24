package com.repetitajuvant.bikesharing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyStatistics {
    
    private int year;
    private int month;
    
    private long totalTickets;
    private long openTickets;
    private long assignedTickets;
    private long inProgressTickets;
    private long completedTickets;
    private long cancelledTickets;
    
    private Map<String, Long> ticketsByIssueType;
    private Map<String, Long> ticketsByTechnician;
    
    private double averageResolutionTimeHours;
    private long bikesInMaintenance;
    
    private String mostCommonIssue;
    private String mostActiveTechnician;
}
