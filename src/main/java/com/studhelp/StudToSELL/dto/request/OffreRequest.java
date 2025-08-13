package com.studhelp.StudToSELL.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class OffreRequest {
    @NotNull(message = "Le montant est obligatoire")
    @Positive(message = "Le montant doit être positif")
    @DecimalMax(value = "9999999.99", message = "Le montant ne peut pas dépasser 9 999 999,99")
    private Double montant;

    @Size(max = 500, message = "Le message ne peut pas dépasser 500 caractères")
    private String message;

    @NotNull(message = "L'ID de l'annonce est obligatoire")
    private Long annonceId;

    // Constructeurs, getters et setters
    public OffreRequest() {}

    public Double getMontant() { return montant; }
    public void setMontant(Double montant) { this.montant = montant; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Long getAnnonceId() { return annonceId; }
    public void setAnnonceId(Long annonceId) { this.annonceId = annonceId; }
}