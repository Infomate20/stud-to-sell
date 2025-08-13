package com.studhelp.StudToSELL.entity;

import com.studhelp.StudToSELL.entity.enums.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "utilisateurs")
@Builder
@AllArgsConstructor
public class Utilisateur {

    // Getters et Setters
    @Setter
    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Getter
    @Column(nullable = false, length = 100)
    private String nom;

    @Setter
    @Getter
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Getter
    @Setter
    @Column(nullable = false)
    private String motDePasse;

    @Setter
    @Getter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Setter
    @Getter
    @Column(length = 20)
    private String telephone;

    @Setter
    @Getter
    @Column(length = 500)
    private String photoProfil;

    @Getter
    @CreationTimestamp
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Getter
    @UpdateTimestamp
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Setter
    @Getter
    @Autowired
    private String otpCode;

    @Setter
    @Getter
    @Autowired
    private LocalDateTime otpExpiration;

    @Getter
    @Column(name="etat")
    private boolean enable;

    // Relations
    @OneToMany(mappedBy = "auteur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Annonce> annonces = new ArrayList<>();

    @OneToMany(mappedBy = "proposeur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Offre> offres = new ArrayList<>();

    // Constructeurs
    public Utilisateur() {}

    public Utilisateur(String nom, String email, String motDePasse, Role role, String otpCode, LocalDateTime otpExpiration,boolean enable) {
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
        this.enable=enable;
        this.otpCode=otpCode;
        this.otpExpiration=otpExpiration;
    }

    public void setDateModification(LocalDateTime dateModification) {
        this.dateModification = dateModification;
    }

    public List<Annonce> getAnnonces() {
        return annonces;
    }

    public void setAnnonces(List<Annonce> annonces) {
        this.annonces = annonces;
    }

    public List<Offre> getOffres() {
        return offres;
    }

    public void setOffres(List<Offre> offres) {
        this.offres = offres;
    }
    public boolean getEnable() {return enable;}

    public void setEnable(boolean enable) {this.enable = enable;}

    public String getOtpCode() {return otpCode;}

    public void setOtpCode(String otpCode) {this.otpCode = otpCode;}

    // Méthodes utilitaires
    public void ajouterAnnonce(Annonce annonce) {
        annonces.add(annonce);
        annonce.setAuteur(this);
    }

    public void supprimerAnnonce(Annonce annonce) {
        annonces.remove(annonce);
        annonce.setAuteur(null);
    }

    @Override
    public String toString() {
        return "Utilisateur{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", etat=" +enable+
                '}';
    }
}