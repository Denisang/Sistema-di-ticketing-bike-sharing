package com.repetitajuvant.bikesharing.model;

public enum TicketStatus {
    OPEN("Aperto"),
    ASSIGNED("Assegnato"),
    IN_PROGRESS("In lavorazione"),
    COMPLETED("Completato"),
    CANCELLED("Annullato");

    private final String description;

    TicketStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
