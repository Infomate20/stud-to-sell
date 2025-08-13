package com.studhelp.StudToSELL.entity;

import com.studhelp.StudToSELL.entity.enums.StatutOffre;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "offres")
public class Offre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 10)
    private Double montant;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutOffre statut = StatutOffre.EN_ATTENTE;

    @Column(name = "est_contre_offre", nullable = false)
    private Boolean estContreOffre = false;

    @CreationTimestamp
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @UpdateTimestamp
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Column(name = "date_reponse")
    private LocalDateTime dateReponse;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "annonce_id", nullable = false)
    private Annonce annonce;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proposeur_id", nullable = false)
    private Utilisateur proposeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offre_parent_id")
    private Offre offreParent;

    @OneToMany(mappedBy = "offreParent", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Offre> contreOffres = new ArrayList<>();

    // Constructeurs
    public Offre() {}

    public Offre(Double montant, String message, Annonce annonce, Utilisateur proposeur) {
        this.montant = montant;
        this.message = message;
        this.annonce = annonce;
        this.proposeur = proposeur;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getMontant() {
        return montant;
    }

    public void setMontant(Double montant) {
        this.montant = montant;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public StatutOffre getStatut() {
        return statut;
    }

    public void setStatut(StatutOffre statut) {
        this.statut = statut;
        if (statut != StatutOffre.EN_ATTENTE) {
            this.dateReponse = LocalDateTime.now();
        }
    }

    public Boolean getEstContreOffre() {
        return estContreOffre;
    }

    public void setEstContreOffre(Boolean estContreOffre) {
        this.estContreOffre = estContreOffre;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public void setDateModification(LocalDateTime dateModification) {
        this.dateModification = dateModification;
    }

    public LocalDateTime getDateReponse() {
        return dateReponse;
    }

    public void setDateReponse(LocalDateTime dateReponse) {
        this.dateReponse = dateReponse;
    }

    public Annonce getAnnonce() {
        return annonce;
    }

    public void setAnnonce(Annonce annonce) {
        this.annonce = annonce;
    }

    public Utilisateur getProposeur() {
        return proposeur;
    }

    public void setProposeur(Utilisateur proposeur) {
        this.proposeur = proposeur;
    }

    public Offre getOffreParent() {
        return offreParent;
    }

    public void setOffreParent(Offre offreParent) {
        this.offreParent = offreParent;
        if (offreParent != null) {
            this.estContreOffre = true;
        }
    }

    public List<Offre> getContreOffres() {
        return contreOffres;
    }

    public void setContreOffres(List<Offre> contreOffres) {
        this.contreOffres = contreOffres;
    }

    // Méthodes utilitaires
    public void ajouterContreOffre(Offre contreOffre) {
        contreOffres.add(contreOffre);
        contreOffre.setOffreParent(this);
    }

    public void supprimerContreOffre(Offre contreOffre) {
        contreOffres.remove(contreOffre);
        contreOffre.setOffreParent(null);
    }

    public boolean peutEtreModifiee() {
        return statut == StatutOffre.EN_ATTENTE;
    }

    @Override
    public String toString() {
        return "Offre{" +
                "id=" + id +
                ", montant=" + montant +
                ", statut=" + statut +
                ", estContreOffre=" + estContreOffre +
                ", dateCreation=" + dateCreation +
                '}';
    }
}