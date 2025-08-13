package com.studhelp.StudToSELL.mapper;


import com.studhelp.StudToSELL.dto.AnnonceDTO;
import com.studhelp.StudToSELL.dto.request.AnnonceRequest;
import com.studhelp.StudToSELL.entity.Annonce;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class AnnonceMapper {

    @Autowired
    private UtilisateurMapper utilisateurMapper;

    @Autowired
    private ImageMapper imageMapper;

    public AnnonceDTO toDTO(Annonce annonce) {
        if (annonce == null) return null;

        AnnonceDTO dto = new AnnonceDTO();
        dto.setId(annonce.getId());
        dto.setTitre(annonce.getTitre());
        dto.setDescription(annonce.getDescription());
        dto.setPrix(annonce.getPrix());
        dto.setType(annonce.getType());
        dto.setVille(annonce.getVille());
        dto.setAdresse(annonce.getAdresse());
        dto.setNombreChambres(annonce.getNombreChambres());
        dto.setSurfaceM2(annonce.getSurfaceM2());
        dto.setMeuble(annonce.getMeuble());
        dto.setAnimauxAutorises(annonce.getAnimauxAutorises());
        dto.setParkingDisponible(annonce.getParkingDisponible());
        dto.setDisponible(annonce.getDisponible());
        dto.setDatePublication(annonce.getDatePublication());
        dto.setAuteur(utilisateurMapper.toDTO(annonce.getAuteur()));
        dto.setImages(annonce.getImages().stream()
                .map(imageMapper::toDTO)
                .collect(Collectors.toList()));
        dto.setNombreOffres(annonce.getOffres().size());

        // Calculer la meilleure offre
        annonce.getOffres().stream()
                .mapToDouble(o -> o.getMontant())
                .max()
                .ifPresent(dto::setMeilleureOffre);

        return dto;
    }

    public Annonce toEntity(AnnonceRequest request) {
        if (request == null) return null;

        Annonce annonce = new Annonce();
        annonce.setTitre(request.getTitre());
        annonce.setDescription(request.getDescription());
        annonce.setPrix(request.getPrix());
        annonce.setType(request.getType());
        annonce.setVille(request.getVille());
        annonce.setAdresse(request.getAdresse());
        annonce.setNombreChambres(request.getNombreChambres());
        annonce.setSurfaceM2(request.getSurfaceM2());
        annonce.setMeuble(request.getMeuble());
        annonce.setAnimauxAutorises(request.getAnimauxAutorises());
        annonce.setParkingDisponible(request.getParkingDisponible());

        return annonce;
    }
}
