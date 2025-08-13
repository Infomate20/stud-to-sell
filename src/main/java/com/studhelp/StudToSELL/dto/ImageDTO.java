package com.studhelp.StudToSELL.dto;

public class ImageDTO {
    private Long id;
    private String nomFichier;
    private String url;
    private String typeContenu;
    private Long taille;
    private String description;
    private Boolean estPrincipale;

    // Constructeurs, getters et setters
    public ImageDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNomFichier() { return nomFichier; }
    public void setNomFichier(String nomFichier) { this.nomFichier = nomFichier; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getTypeContenu() { return typeContenu; }
    public void setTypeContenu(String typeContenu) { this.typeContenu = typeContenu; }

    public Long getTaille() { return taille; }
    public void setTaille(Long taille) { this.taille = taille; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getEstPrincipale() { return estPrincipale; }
    public void setEstPrincipale(Boolean estPrincipale) { this.estPrincipale = estPrincipale; }
}