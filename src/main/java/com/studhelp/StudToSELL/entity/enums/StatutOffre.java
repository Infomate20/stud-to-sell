package com.studhelp.StudToSELL.entity.enums;

public enum StatutOffre {
    EN_ATTENTE("En attente"),
    ACCEPTEE("Acceptée"),
    REFUSEE("Refusée"),
    CONTRE_OFFRE("Contre-offre");

    private final String description;

    StatutOffre(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}