package com.studhelp.StudToSELL.dto.request;

import jakarta.validation.constraints.*;

public class OffreModificationRequest {
    @NotNull(message = "Le montant est obligatoire")
    @Positive(message = "Le montant doit être positif")
    @DecimalMax(value = "9999999.99", message = "Le montant ne peut pas dépasser 9 999 999,99")
    private Double montant;

    @Size(max = 500, message = "Le message ne peut pas dépasser 500 caractères")
    private String message;

    // Constructeurs, getters et setters
    public OffreModificationRequest() {}

    public Double getMontant() { return montant; }
    public void setMontant(Double montant) { this.montant = montant; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}