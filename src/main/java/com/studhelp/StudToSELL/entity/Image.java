package com.studhelp.StudToSELL.entity;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "images")
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String nomFichier;

    @Column(nullable = false, length = 500)
    private String cheminFichier;

    @Column(name = "type_contenu", length = 100)
    private String typeContenu;

    private Long taille;

    @Column(length = 500)
    private String description;

    @Column(name = "est_principale")
    private Boolean estPrincipale = false;

    @CreationTimestamp
    @Column(name = "date_upload", nullable = false, updatable = false)
    private LocalDateTime dateUpload;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "annonce_id", nullable = false)
    private Annonce annonce;

    // Constructeurs
    public Image() {}

    public Image(String nomFichier, String cheminFichier, String typeContenu, Long taille, Annonce annonce) {
        this.nomFichier = nomFichier;
        this.cheminFichier = cheminFichier;
        this.typeContenu = typeContenu;
        this.taille = taille;
        this.annonce = annonce;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomFichier() {
        return nomFichier;
    }

    public void setNomFichier(String nomFichier) {
        this.nomFichier = nomFichier;
    }

    public String getCheminFichier() {
        return cheminFichier;
    }

    public void setCheminFichier(String cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    public String getTypeContenu() {
        return typeContenu;
    }

    public void setTypeContenu(String typeContenu) {
        this.typeContenu = typeContenu;
    }

    public Long getTaille() {
        return taille;
    }

    public void setTaille(Long taille) {
        this.taille = taille;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getEstPrincipale() {
        return estPrincipale;
    }

    public void setEstPrincipale(Boolean estPrincipale) {
        this.estPrincipale = estPrincipale;
    }

    public LocalDateTime getDateUpload() {
        return dateUpload;
    }

    public void setDateUpload(LocalDateTime dateUpload) {
        this.dateUpload = dateUpload;
    }

    public Annonce getAnnonce() {
        return annonce;
    }

    public void setAnnonce(Annonce annonce) {
        this.annonce = annonce;
    }

    @Override
    public String toString() {
        return "Image{" +
                "id=" + id +
                ", nomFichier='" + nomFichier + '\'' +
                ", typeContenu='" + typeContenu + '\'' +
                ", taille=" + taille +
                '}';
    }
}