package com.studhelp.StudToSELL.dto;

import com.studhelp.StudToSELL.entity.enums.Role;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class UtilisateurDTO {
    private Long id;
    private String nom;
    private String email;
    private Role role;
    private String telephone;
    private String photoProfil;

    public boolean getEnable() {
        return enable;
    }

    public void setEnable(boolean enable) {
        this.enable = enable;
    }

    private boolean enable;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateCreation;

    private long nombreAnnonces;
    private long nombreOffres;

    // Constructeurs
    public UtilisateurDTO() {}

    public UtilisateurDTO(Long id, String nom, String email, Role role) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.role = role;
        this.enable= false;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getPhotoProfil() { return photoProfil; }
    public void setPhotoProfil(String photoProfil) { this.photoProfil = photoProfil; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public long getNombreAnnonces() { return nombreAnnonces; }
    public void setNombreAnnonces(long nombreAnnonces) { this.nombreAnnonces = nombreAnnonces; }

    public long getNombreOffres() { return nombreOffres; }
    public void setNombreOffres(long nombreOffres) { this.nombreOffres = nombreOffres; }
}