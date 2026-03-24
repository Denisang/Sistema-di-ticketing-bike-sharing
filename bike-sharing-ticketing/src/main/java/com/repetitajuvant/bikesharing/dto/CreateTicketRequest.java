package com.repetitajuvant.bikesharing.dto;

import com.repetitajuvant.bikesharing.model.IssueType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateTicketRequest {
    
    @NotNull(message = "L'ID della bici è obbligatorio")
    private Long bikeId;
    
    @NotNull(message = "Il tipo di problema è obbligatorio")
    private IssueType issueType;
    
    @NotBlank(message = "La descrizione è obbligatoria")
    private String description;
    
    @NotBlank(message = "Il nome del segnalatore è obbligatorio")
    private String reportedBy;
    
    private Integer priority = 1; // Default: bassa priorità
}
