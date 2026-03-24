package com.repetitajuvant.bikesharing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentResponse {
    
    private int techniciansUsed;
    private int totalTicketsAssigned;
    private Map<String, Integer> assignmentsByTechnician;
    private List<String> messages;
}
