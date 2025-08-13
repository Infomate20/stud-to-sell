package com.studhelp.StudToSELL.dto;


import com.studhelp.StudToSELL.entity.enums.TypeAnnonce;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

public class AnnonceDTO {
    private Long id;
    private String titre;
    private String description;
    private Double prix;
    private TypeAnnonce type;
    private String ville;
    private String adresse;
    private Integer nombreChambres;
    private Double surfaceM2;
    private Boolean meuble;
    private Boolean animauxAutorises;
    private Boolean parkingDisponible;
    private Boolean disponible;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime datePublication;

    private UtilisateurDTO auteur;
    private List<ImageDTO> images;
    private long nombreOffres;
    private Double meilleureOffre;

    // Constructeurs, getters et setters
    public AnnonceDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getPrix() { return prix; }
    public void setPrix(Double prix) { this.prix = prix; }

    public TypeAnnonce getType() { return type; }
    public void setType(TypeAnnonce type) { this.type = type; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public Integer getNombreChambres() { return nombreChambres; }
    public void setNombreChambres(Integer nombreChambres) { this.nombreChambres = nombreChambres; }

    public Double getSurfaceM2() { return surfaceM2; }
    public void setSurfaceM2(Double surfaceM2) { this.surfaceM2 = surfaceM2; }

    public Boolean getMeuble() { return meuble; }
    public void setMeuble(Boolean meuble) { this.meuble = meuble; }

    public Boolean getAnimauxAutorises() { return animauxAutorises; }
    public void setAnimauxAutorises(Boolean animauxAutorises) { this.animauxAutorises = animauxAutorises; }

    public Boolean getParkingDisponible() { return parkingDisponible; }
    public void setParkingDisponible(Boolean parkingDisponible) { this.parkingDisponible = parkingDisponible; }

    public Boolean getDisponible() { return disponible; }
    public void setDisponible(Boolean disponible) { this.disponible = disponible; }

    public LocalDateTime getDatePublication() { return datePublication; }
    public void setDatePublication(LocalDateTime datePublication) { this.datePublication = datePublication; }

    public UtilisateurDTO getAuteur() { return auteur; }
    public void setAuteur(UtilisateurDTO auteur) { this.auteur = auteur; }

    public List<ImageDTO> getImages() { return images; }
    public void setImages(List<ImageDTO> images) { this.images = images; }

    public long getNombreOffres() { return nombreOffres; }
    public void setNombreOffres(long nombreOffres) { this.nombreOffres = nombreOffres; }

    public Double getMeilleureOffre() { return meilleureOffre; }
    public void setMeilleureOffre(Double meilleureOffre) { this.meilleureOffre = meilleureOffre; }
}