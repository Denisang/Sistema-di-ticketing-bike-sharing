package com.repetitajuvant.bikesharing.dto;

import com.repetitajuvant.bikesharing.model.TicketStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateTicketStatusRequest {
    
    @NotNull(message = "Lo stato è obbligatorio")
    private TicketStatus status;
    
    private String technicianNotes;
}
