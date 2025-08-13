package com.studhelp.StudToSELL.mapper;

import com.studhelp.StudToSELL.dto.OffreDTO;
import com.studhelp.StudToSELL.dto.request.OffreRequest;
import com.studhelp.StudToSELL.entity.Offre;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class OffreMapper {

    @Autowired
    private AnnonceMapper annonceMapper;

    @Autowired
    private UtilisateurMapper utilisateurMapper;

    public OffreDTO toDTO(Offre offre) {
        if (offre == null) return null;

        OffreDTO dto = new OffreDTO();
        dto.setId(offre.getId());
        dto.setMontant(offre.getMontant());
        dto.setMessage(offre.getMessage());
        dto.setStatut(offre.getStatut());
        dto.setEstContreOffre(offre.getEstContreOffre());
        dto.setDateCreation(offre.getDateCreation());
        dto.setDateReponse(offre.getDateReponse());

        // Mapper l'annonce (version simplifiée pour éviter la récursion)
        if (offre.getAnnonce() != null) {
            dto.setAnnonce(annonceMapper.toDTO(offre.getAnnonce()));
        }

        // Mapper le proposeur
        if (offre.getProposeur() != null) {
            dto.setProposeur(utilisateurMapper.toDTO(offre.getProposeur()));
        }

        // Mapper les contre-offres
        if (offre.getContreOffres() != null && !offre.getContreOffres().isEmpty()) {
            dto.setContreOffres(offre.getContreOffres().stream()
                    .map(this::toDTO)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    public Offre toEntity(OffreRequest request) {
        if (request == null) return null;

        Offre offre = new Offre();
        offre.setMontant(request.getMontant());
        offre.setMessage(request.getMessage());

        return offre;
    }
}