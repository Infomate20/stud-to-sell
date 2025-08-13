package com.studhelp.StudToSELL.mapper;


import com.studhelp.StudToSELL.dto.UtilisateurDTO;
import com.studhelp.StudToSELL.dto.request.UtilisateurRequest;
import com.studhelp.StudToSELL.entity.Utilisateur;
import org.springframework.stereotype.Component;

@Component
public class UtilisateurMapper {

    public UtilisateurDTO toDTO(Utilisateur utilisateur) {
        if (utilisateur == null) return null;

        UtilisateurDTO dto = new UtilisateurDTO();
        dto.setId(utilisateur.getId());
        dto.setNom(utilisateur.getNom());
        dto.setEmail(utilisateur.getEmail());
        dto.setRole(utilisateur.getRole());
        dto.setTelephone(utilisateur.getTelephone());
        dto.setPhotoProfil(utilisateur.getPhotoProfil());
        dto.setDateCreation(utilisateur.getDateCreation());
        dto.setNombreAnnonces(utilisateur.getAnnonces().size());
        dto.setNombreOffres(utilisateur.getOffres().size());

        return dto;
    }

    public Utilisateur toEntity(UtilisateurRequest request) {
        if (request == null) return null;

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(request.getNom());
        utilisateur.setEmail(request.getEmail());
        utilisateur.setMotDePasse(request.getMotDePasse());
        utilisateur.setRole(request.getRole());
        utilisateur.setTelephone(request.getTelephone());
        utilisateur.setPhotoProfil(request.getPhotoProfil());

        return utilisateur;
    }

    public void updateEntityFromRequest(Utilisateur utilisateur, UtilisateurRequest request) {
        if (request.getNom() != null) utilisateur.setNom(request.getNom());
        if (request.getEmail() != null) utilisateur.setEmail(request.getEmail());
        if (request.getTelephone() != null) utilisateur.setTelephone(request.getTelephone());
        if (request.getPhotoProfil() != null) utilisateur.setPhotoProfil(request.getPhotoProfil());
    }
}
