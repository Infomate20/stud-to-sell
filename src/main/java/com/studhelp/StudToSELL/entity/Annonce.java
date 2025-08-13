package com.studhelp.StudToSELL.entity;
import com.studhelp.StudToSELL.entity.enums.TypeAnnonce;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "annonces")
public class Annonce {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 10)
    private Double prix;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeAnnonce type;

    @Column(nullable = false, length = 100)
    private String ville;

    @Column(length = 300)
    private String adresse;

    @Column(name = "nombre_chambres")
    private Integer nombreChambres;

    @Column(name = "surface_m2")
    private Double surfaceM2;

    private Boolean meuble;

    @Column(name = "animaux_autorises")
    private Boolean animauxAutorises;

    @Column(name = "parking_disponible")
    private Boolean parkingDisponible;

    @Column(nullable = false)
    private Boolean disponible = true;

    @CreationTimestamp
    @Column(name = "date_publication", nullable = false, updatable = false)
    private LocalDateTime datePublication;

    @UpdateTimestamp
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur;

    @OneToMany(mappedBy = "annonce", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Image> images = new ArrayList<>();

    @OneToMany(mappedBy = "annonce", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Offre> offres = new ArrayList<>();

    // Constructeurs
    public Annonce() {}

    public Annonce(String titre, String description, Double prix, TypeAnnonce type, String ville, Utilisateur auteur) {
        this.titre = titre;
        this.description = description;
        this.prix = prix;
        this.type = type;
        this.ville = ville;
        this.auteur = auteur;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrix() {
        return prix;
    }

    public void setPrix(Double prix) {
        this.prix = prix;
    }

    public TypeAnnonce getType() {
        return type;
    }

    public void setType(TypeAnnonce type) {
        this.type = type;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public Integer getNombreChambres() {
        return nombreChambres;
    }

    public void setNombreChambres(Integer nombreChambres) {
        this.nombreChambres = nombreChambres;
    }

    public Double getSurfaceM2() {
        return surfaceM2;
    }

    public void setSurfaceM2(Double surfaceM2) {
        this.surfaceM2 = surfaceM2;
    }

    public Boolean getMeuble() {
        return meuble;
    }

    public void setMeuble(Boolean meuble) {
        this.meuble = meuble;
    }

    public Boolean getAnimauxAutorises() {
        return animauxAutorises;
    }

    public void setAnimauxAutorises(Boolean animauxAutorises) {
        this.animauxAutorises = animauxAutorises;
    }

    public Boolean getParkingDisponible() {
        return parkingDisponible;
    }

    public void setParkingDisponible(Boolean parkingDisponible) {
        this.parkingDisponible = parkingDisponible;
    }

    public Boolean getDisponible() {
        return disponible;
    }

    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }

    public LocalDateTime getDatePublication() {
        return datePublication;
    }

    public void setDatePublication(LocalDateTime datePublication) {
        this.datePublication = datePublication;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public void setDateModification(LocalDateTime dateModification) {
        this.dateModification = dateModification;
    }

    public Utilisateur getAuteur() {
        return auteur;
    }

    public void setAuteur(Utilisateur auteur) {
        this.auteur = auteur;
    }

    public List<Image> getImages() {
        return images;
    }

    public void setImages(List<Image> images) {
        this.images = images;
    }

    public List<Offre> getOffres() {
        return offres;
    }

    public void setOffres(List<Offre> offres) {
        this.offres = offres;
    }

    // Méthodes utilitaires
    public void ajouterImage(Image image) {
        images.add(image);
        image.setAnnonce(this);
    }

    public void supprimerImage(Image image) {
        images.remove(image);
        image.setAnnonce(null);
    }

    public void ajouterOffre(Offre offre) {
        offres.add(offre);
        offre.setAnnonce(this);
    }

    public void supprimerOffre(Offre offre) {
        offres.remove(offre);
        offre.setAnnonce(null);
    }

    @Override
    public String toString() {
        return "Annonce{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", prix=" + prix +
                ", type=" + type +
                ", ville='" + ville + '\'' +
                ", disponible=" + disponible +
                '}';
    }
}