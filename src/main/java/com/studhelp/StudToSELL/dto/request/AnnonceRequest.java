package com.studhelp.StudToSELL.dto.request;

import com.studhelp.StudToSELL.entity.enums.TypeAnnonce;
import jakarta.validation.constraints.*;

public class AnnonceRequest {
    @NotBlank(message = "Le titre est obligatoire")
    @Size(min = 5, max = 200, message = "Le titre doit contenir entre 5 et 200 caractères")
    private String titre;

    @Size(max = 2000, message = "La description ne peut pas dépasser 2000 caractères")
    private String description;

    @NotNull(message = "Le prix est obligatoire")
    @Positive(message = "Le prix doit être positif")
    @DecimalMax(value = "9999999.99", message = "Le prix ne peut pas dépasser 9 999 999,99")
    private Double prix;

    @NotNull(message = "Le type d'annonce est obligatoire")
    private TypeAnnonce type;

    @NotBlank(message = "La ville est obligatoire")
    @Size(min = 2, max = 100, message = "La ville doit contenir entre 2 et 100 caractères")
    private String ville;

    @Size(max = 300, message = "L'adresse ne peut pas dépasser 300 caractères")
    private String adresse;

    @Min(value = 1, message = "Le nombre de chambres doit être au moins 1")
    @Max(value = 20, message = "Le nombre de chambres ne peut pas dépasser 20")
    private Integer nombreChambres;

    @Positive(message = "La surface doit être positive")
    @DecimalMax(value = "9999.99", message = "La surface ne peut pas dépasser 9999,99 m²")
    private Double surfaceM2;

    private Boolean meuble;
    private Boolean animauxAutorises;
    private Boolean parkingDisponible;

    // Constructeurs, getters et setters
    public AnnonceRequest() {}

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
}