package com.repetitajuvant.bikesharing.model;

public enum IssueType {
    BRAKES_WORN("Freni usurati"),
    FLAT_TIRE("Gomme sgonfie"),
    LIGHTS_NOT_WORKING("Luci non funzionanti"),
    CHAIN_PROBLEM("Problema catena"),
    SEAT_DAMAGED("Sella danneggiata"),
    OTHER("Altro");

    private final String description;

    IssueType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
