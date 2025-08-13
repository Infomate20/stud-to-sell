package com.studhelp.StudToSELL.entity.enums;

public enum TypeAnnonce {
    VENTE("Vente"),
    LOCATION("Location"),
    CITE_UNIVERSITAIRE("Cité universitaire");

    private final String description;

    TypeAnnonce(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}