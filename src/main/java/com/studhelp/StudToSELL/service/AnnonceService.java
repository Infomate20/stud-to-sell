package com.studhelp.StudToSELL.service;


import com.studhelp.StudToSELL.entity.Annonce;
import com.studhelp.StudToSELL.entity.Utilisateur;
import com.studhelp.StudToSELL.entity.enums.TypeAnnonce;
import com.studhelp.StudToSELL.exception.AccessDeniedException;
import com.studhelp.StudToSELL.exception.BusinessException;
import com.studhelp.StudToSELL.exception.ResourceNotFoundException;
import com.studhelp.StudToSELL.repository.AnnonceRepository;
import com.studhelp.StudToSELL.repository.ImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AnnonceService {

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurService utilisateurService;
    @Autowired
    private ImageRepository imageRepository;
//    @Autowired
//  private ImageService imageService;

    // Créer une annonce
    public Annonce creerAnnonce(Annonce annonce, String emailAuteur) {
        Utilisateur auteur = utilisateurService.obtenirUtilisateurParEmailObligatoire(emailAuteur);

        // Valider les données de l'annonce
        validerDonneesAnnonce(annonce);

        annonce.setAuteur(auteur);
        annonce.setDisponible(true);

        return annonceRepository.save(annonce);
    }

    // Récupérer toutes les annonces disponibles
    @Transactional(readOnly = true)
    public Page<Annonce> obtenirAnnoncesDisponibles(Pageable pageable) {
        return annonceRepository.findAllDisponibles(pageable);
    }

    // Récupérer une annonce par ID
    @Transactional(readOnly = true)
    public Annonce obtenirAnnonceParId(Long id) {
        return annonceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("annonces", "id", id));
    }

    // Récupérer une annonce avec ses images
    @Transactional(readOnly = true)
    public Optional<Annonce> obtenirAnnonceAvecImages(Long id) {
        return annonceRepository.findByIdWithImages(id);
    }

    // Récupérer une annonce avec images et auteur
    @Transactional(readOnly = true)
    public Optional<Annonce> obtenirAnnonceComplete(Long id) {
        return annonceRepository.findByIdWithImagesAndAuteur(id);
    }

    // Récupérer les annonces d'un auteur
    @Transactional(readOnly = true)
    public List<Annonce> obtenirAnnoncesParAuteur(Long auteurId) {
        return annonceRepository.findByAuteurId(auteurId);
    }

    @Transactional(readOnly = true)
    public Page<Annonce> obtenirAnnoncesParAuteur(Long auteurId, Pageable pageable) {
        return annonceRepository.findByAuteurId(auteurId, pageable);
    }

    // Récupérer les annonces par type
    @Transactional(readOnly = true)
    public Page<Annonce> obtenirAnnoncesParType(TypeAnnonce type, Pageable pageable) {
        return annonceRepository.findByTypeAndDisponible(type, pageable);
    }

    // Recherche par ville
    @Transactional(readOnly = true)
    public Page<Annonce> rechercherParVille(String ville, Pageable pageable) {
        return annonceRepository.findByVilleContainingIgnoreCaseAndDisponible(ville, pageable);
    }

    // Recherche par prix maximum
    @Transactional(readOnly = true)
    public Page<Annonce> rechercherParPrixMaximum(Double prixMax, Pageable pageable) {
        return annonceRepository.findByPrixLessThanEqualAndDisponible(prixMax, pageable);
    }

    // Recherche par gamme de prix
    @Transactional(readOnly = true)
    public Page<Annonce> rechercherParGammeDePrix(Double prixMin, Double prixMax, Pageable pageable) {
        return annonceRepository.findByPrixBetweenAndDisponible(prixMin, prixMax, pageable);
    }

    // Recherche multicritères
    @Transactional(readOnly = true)
    public Page<Annonce> rechercherAnnonces(
            String ville,
            TypeAnnonce type,
            Double prixMin,
            Double prixMax,
            Integer nombreChambres,
            Boolean meuble,
            Boolean animauxAutorises,
            Boolean parkingDisponible,
            Double surfaceMin,
            Pageable pageable) {

        return annonceRepository.findByFiltres(
                ville, type, prixMin, prixMax, nombreChambres,
                meuble, animauxAutorises, parkingDisponible, surfaceMin, pageable);
    }

    // Recherche textuelle
    @Transactional(readOnly = true)
    public Page<Annonce> rechercherParMotCle(String motCle, Pageable pageable) {
        return annonceRepository.findByMotCle(motCle, pageable);
    }

    // Récupérer les annonces récentes
    @Transactional(readOnly = true)
    public List<Annonce> obtenirAnnoncesRecentes(int nombreJours) {
        LocalDateTime dateDebut = LocalDateTime.now().minusDays(nombreJours);
        return annonceRepository.findAnnoncesRecentes(dateDebut);
    }

    // Récupérer les annonces populaires
    @Transactional(readOnly = true)
    public Page<Annonce> obtenirAnnoncesPopulaires(Pageable pageable) {
        return annonceRepository.findAnnoncesPopulaires(pageable);
    }

    // Récupérer les annonces similaires
    @Transactional(readOnly = true)
    public List<Annonce> obtenirAnnoncesSimilaires(Long annonceId, int limite) {
        Annonce annonce = obtenirAnnonceParId(annonceId);

        // Définir une fourchette de prix (±20%)
        Double prixMin = annonce.getPrix() * 0.8;
        Double prixMax = annonce.getPrix() * 1.2;

        return annonceRepository.findAnnoncesSimilaires(
                annonce.getVille(),
                annonce.getType(),
                prixMin,
                prixMax,
                annonce.getPrix(),
                annonceId,
                Pageable.ofSize(limite)
        );
    }

    // Modifier une annonce
    public Annonce modifierAnnonce(Long id, Annonce annonceModifiee, String emailUtilisateur) {
        Annonce annonceExistante = obtenirAnnonceParId(id);

        // Vérifier que l'utilisateur est l'auteur
        verifierAutorisation(annonceExistante, emailUtilisateur);

        // Valider les nouvelles données
        validerDonneesAnnonce(annonceModifiee);

        // Mettre à jour les champs modifiables
        if (annonceModifiee.getTitre() != null) {
            annonceExistante.setTitre(annonceModifiee.getTitre());
        }
        if (annonceModifiee.getDescription() != null) {
            annonceExistante.setDescription(annonceModifiee.getDescription());
        }
        if (annonceModifiee.getPrix() != null) {
            annonceExistante.setPrix(annonceModifiee.getPrix());
        }
        if (annonceModifiee.getVille() != null) {
            annonceExistante.setVille(annonceModifiee.getVille());
        }
        if (annonceModifiee.getAdresse() != null) {
            annonceExistante.setAdresse(annonceModifiee.getAdresse());
        }
        if (annonceModifiee.getNombreChambres() != null) {
            annonceExistante.setNombreChambres(annonceModifiee.getNombreChambres());
        }
        if (annonceModifiee.getSurfaceM2() != null) {
            annonceExistante.setSurfaceM2(annonceModifiee.getSurfaceM2());
        }
        if (annonceModifiee.getMeuble() != null) {
            annonceExistante.setMeuble(annonceModifiee.getMeuble());
        }
        if (annonceModifiee.getAnimauxAutorises() != null) {
            annonceExistante.setAnimauxAutorises(annonceModifiee.getAnimauxAutorises());
        }
        if (annonceModifiee.getParkingDisponible() != null) {
            annonceExistante.setParkingDisponible(annonceModifiee.getParkingDisponible());
        }

        return annonceRepository.save(annonceExistante);
    }

    // Marquer une annonce comme indisponible
    public void marquerIndisponible(Long id, String emailUtilisateur) {
        Annonce annonce = obtenirAnnonceParId(id);
        verifierAutorisation(annonce, emailUtilisateur);

        annonceRepository.marquerIndisponible(id);
    }

    // Marquer une annonce comme disponible
    public Annonce marquerDisponible(Long id, String emailUtilisateur) {
        Annonce annonce = obtenirAnnonceParId(id);
        verifierAutorisation(annonce, emailUtilisateur);

        annonce.setDisponible(true);
        return annonceRepository.save(annonce);
    }

    // Supprimer une annonce
    public void supprimerAnnonce(Long id, String emailUtilisateur) {
        Annonce annonce = obtenirAnnonceParId(id);
        verifierAutorisation(annonce, emailUtilisateur);

        // Supprimer directement les images via le repository
        // (vous devrez peut-être créer cette méthode dans ImageRepository)
        imageRepository.deleteByAnnonceId(id);

        annonceRepository.delete(annonce);
    }
//    public void supprimerAnnonce(Long id, String emailUtilisateur) {
//        Annonce annonce = obtenirAnnonceParId(id);
//        verifierAutorisation(annonce, emailUtilisateur);
//
//        // Supprimer les images associées
//        imageService.supprimerToutesLesImagesAnnonce(id);
//
//        annonceRepository.delete(annonce);
//    }

    // Statistiques
    @Transactional(readOnly = true)
    public List<Object[]> obtenirStatistiquesParType() {
        return annonceRepository.countByType();
    }

    @Transactional(readOnly = true)
    public List<Object[]> obtenirStatistiquesParVille() {
        return annonceRepository.countByVille();
    }

    @Transactional(readOnly = true)
    public List<Object[]> obtenirPrixMoyenParType() {
        return annonceRepository.avgPrixByType();
    }

    // Nettoyer les annonces anciennes
    public void nettoyerAnnoncesAnciennes(int nombreJours) {
        LocalDateTime dateLimit = LocalDateTime.now().minusDays(nombreJours);
        annonceRepository.supprimerAnnoncesAnciennes(dateLimit);
    }

    // Méthodes utilitaires privées
    private void validerDonneesAnnonce(Annonce annonce) {
        if (annonce.getTitre() == null || annonce.getTitre().trim().isEmpty()) {
            throw new BusinessException("Le titre de l'annonce est obligatoire");
        }

        if (annonce.getPrix() == null || annonce.getPrix() <= 0) {
            throw new BusinessException("Le prix doit être positif");
        }

        if (annonce.getType() == null) {
            throw new BusinessException("Le type d'annonce est obligatoire");
        }

        if (annonce.getVille() == null || annonce.getVille().trim().isEmpty()) {
            throw new BusinessException("La ville est obligatoire");
        }

        // Validation selon le type d'annonce
        if (annonce.getType() == TypeAnnonce.CITE_UNIVERSITAIRE) {
            if (annonce.getNombreChambres() == null || annonce.getNombreChambres() <= 0) {
                throw new BusinessException("Le nombre de chambres est obligatoire pour les cités universitaires");
            }
        }
    }

    private void verifierAutorisation(Annonce annonce, String emailUtilisateur) {
        if (!annonce.getAuteur().getEmail().equals(emailUtilisateur)) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à modifier cette annonce");
        }
    }

    @Transactional(readOnly = true)
    public boolean peutModifierAnnonce(Long annonceId, String emailUtilisateur) {
        try {
            Annonce annonce = obtenirAnnonceParId(annonceId);
            return annonce.getAuteur().getEmail().equals(emailUtilisateur);
        } catch (ResourceNotFoundException e) {
            return false;
        }
    }
}