package com.studhelp.StudToSELL.dto;

import com.studhelp.StudToSELL.entity.enums.StatutOffre;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

public class OffreDTO {
    private Long id;
    private Double montant;
    private String message;
    private StatutOffre statut;
    private Boolean estContreOffre;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateCreation;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateReponse;

    private AnnonceDTO annonce;
    private UtilisateurDTO proposeur;
    private List<OffreDTO> contreOffres;

    // Constructeurs, getters et setters
    public OffreDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Double getMontant() { return montant; }
    public void setMontant(Double montant) { this.montant = montant; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public StatutOffre getStatut() { return statut; }
    public void setStatut(StatutOffre statut) { this.statut = statut; }

    public Boolean getEstContreOffre() { return estContreOffre; }
    public void setEstContreOffre(Boolean estContreOffre) { this.estContreOffre = estContreOffre; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateReponse() { return dateReponse; }
    public void setDateReponse(LocalDateTime dateReponse) { this.dateReponse = dateReponse; }

    public AnnonceDTO getAnnonce() { return annonce; }
    public void setAnnonce(AnnonceDTO annonce) { this.annonce = annonce; }

    public UtilisateurDTO getProposeur() { return proposeur; }
    public void setProposeur(UtilisateurDTO proposeur) { this.proposeur = proposeur; }

    public List<OffreDTO> getContreOffres() { return contreOffres; }
    public void setContreOffres(List<OffreDTO> contreOffres) { this.contreOffres = contreOffres; }
}