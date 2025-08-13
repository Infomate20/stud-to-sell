package com.studhelp.StudToSELL.service;


import com.studhelp.StudToSELL.entity.Annonce;
import com.studhelp.StudToSELL.entity.Offre;
import com.studhelp.StudToSELL.entity.Utilisateur;
import com.studhelp.StudToSELL.entity.enums.StatutOffre;
import com.studhelp.StudToSELL.exception.AccessDeniedException;
import com.studhelp.StudToSELL.exception.BusinessException;
import com.studhelp.StudToSELL.exception.ResourceNotFoundException;
import com.studhelp.StudToSELL.repository.OffreRepository;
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
public class OffreService {

    @Autowired
    private OffreRepository offreRepository;

    @Autowired
    private AnnonceService annonceService;

    @Autowired
    private UtilisateurService utilisateurService;

    // Créer une offre
    public Offre creerOffre(Offre offre, Long annonceId, String emailProposeur) {
        Utilisateur proposeur = utilisateurService.obtenirUtilisateurParEmailObligatoire(emailProposeur);
        Annonce annonce = annonceService.obtenirAnnonceParId(annonceId);

        // Validations métier
        validerOffre(offre, annonce, proposeur);

        offre.setAnnonce(annonce);
        offre.setProposeur(proposeur);
        offre.setStatut(StatutOffre.EN_ATTENTE);

        return offreRepository.save(offre);
    }

    // Créer une contre-offre
    public Offre creerContreOffre(Offre contreOffre, Long offreParentId, String emailAuteur) {
        Offre offreParent = obtenirOffreParId(offreParentId);
        Utilisateur auteur = utilisateurService.obtenirUtilisateurParEmailObligatoire(emailAuteur);

        // Vérifier que l'utilisateur est l'auteur de l'annonce
        if (!offreParent.getAnnonce().getAuteur().getId().equals(auteur.getId())) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à faire une contre-offre sur cette annonce");
        }

        // Vérifier que l'offre parent est en attente
        if (offreParent.getStatut() != StatutOffre.EN_ATTENTE) {
            throw new BusinessException("Impossible de faire une contre-offre sur une offre qui n'est plus en attente");
        }

        // Valider la contre-offre
        validerContreOffre(contreOffre, offreParent);

        contreOffre.setAnnonce(offreParent.getAnnonce());
        contreOffre.setProposeur(offreParent.getProposeur());
        contreOffre.setOffreParent(offreParent);
        contreOffre.setEstContreOffre(true);
        contreOffre.setStatut(StatutOffre.EN_ATTENTE);

        // Marquer l'offre parent comme ayant une contre-offre
        offreParent.setStatut(StatutOffre.CONTRE_OFFRE);
        offreRepository.save(offreParent);

        return offreRepository.save(contreOffre);
    }

    // Récupérer une offre par ID
    @Transactional(readOnly = true)
    public Offre obtenirOffreParId(Long id) {
        return offreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offre", "id", id));
    }

    // Récupérer une offre avec tous les détails
    @Transactional(readOnly = true)
    public Optional<Offre> obtenirOffreAvecDetails(Long id) {
        return offreRepository.findByIdWithDetails(id);
    }

    // Récupérer les offres d'une annonce
    @Transactional(readOnly = true)
    public List<Offre> obtenirOffresParAnnonce(Long annonceId) {
        return offreRepository.findByAnnonceId(annonceId);
    }

    @Transactional(readOnly = true)
    public Page<Offre> obtenirOffresParAnnonce(Long annonceId, Pageable pageable) {
        return offreRepository.findByAnnonceId(annonceId, pageable);
    }

    // Récupérer les offres envoyées par un utilisateur
    @Transactional(readOnly = true)
    public List<Offre> obtenirOffresEnvoyees(String emailUtilisateur) {
        Utilisateur utilisateur = utilisateurService.obtenirUtilisateurParEmailObligatoire(emailUtilisateur);
        return offreRepository.findByProposeurId(utilisateur.getId());
    }

    @Transactional(readOnly = true)
    public Page<Offre> obtenirOffresEnvoyees(String emailUtilisateur, Pageable pageable) {
        Utilisateur utilisateur = utilisateurService.obtenirUtilisateurParEmailObligatoire(emailUtilisateur);
        return offreRepository.findByProposeurId(utilisateur.getId(), pageable);
    }

    // Récupérer les offres reçues par un auteur
    @Transactional(readOnly = true)
    public List<Offre> obtenirOffresRecues(String emailAuteur) {
        Utilisateur auteur = utilisateurService.obtenirUtilisateurParEmailObligatoire(emailAuteur);
        return offreRepository.findOffresRecuesParAuteur(auteur.getId());
    }

    @Transactional(readOnly = true)
    public Page<Offre> obtenirOffresRecues(String emailAuteur, Pageable pageable) {
        Utilisateur auteur = utilisateurService.obtenirUtilisateurParEmailObligatoire(emailAuteur);
        return offreRepository.findOffresRecuesParAuteur(auteur.getId(), pageable);
    }

    // Récupérer les offres en attente pour un auteur
    @Transactional(readOnly = true)
    public List<Offre> obtenirOffresEnAttente(String emailAuteur) {
        Utilisateur auteur = utilisateurService.obtenirUtilisateurParEmailObligatoire(emailAuteur);
        return offreRepository.findOffresEnAttenteParAuteur(auteur.getId());
    }

    // Récupérer les contre-offres d'une offre
    @Transactional(readOnly = true)
    public List<Offre> obtenirContreOffres(Long offreParentId) {
        return offreRepository.findContreOffres(offreParentId);
    }

    // Accepter une offre
    public Offre accepterOffre(Long offreId, String emailAuteur) {
        Offre offre = obtenirOffreParId(offreId);

        // Vérifier que l'utilisateur est l'auteur de l'annonce
        verifierAutorisationAuteur(offre, emailAuteur);

        // Vérifier que l'offre peut être acceptée
        if (offre.getStatut() != StatutOffre.EN_ATTENTE) {
            throw new BusinessException("Cette offre ne peut plus être acceptée");
        }

        // Marquer l'offre comme acceptée
        offre.setStatut(StatutOffre.ACCEPTEE);
        offre.setDateReponse(LocalDateTime.now());

        // Marquer l'annonce comme indisponible
        annonceService.marquerIndisponible(offre.getAnnonce().getId(), emailAuteur);

        // Refuser automatiquement toutes les autres offres en attente pour cette annonce
        offreRepository.refuserToutesLesOffresEnAttente(offre.getAnnonce().getId());

        return offreRepository.save(offre);
    }

    // Refuser une offre
    public Offre refuserOffre(Long offreId, String emailAuteur) {
        Offre offre = obtenirOffreParId(offreId);

        // Vérifier que l'utilisateur est l'auteur de l'annonce
        verifierAutorisationAuteur(offre, emailAuteur);

        // Vérifier que l'offre peut être refusée
        if (offre.getStatut() != StatutOffre.EN_ATTENTE) {
            throw new BusinessException("Cette offre ne peut plus être refusée");
        }

        offre.setStatut(StatutOffre.REFUSEE);
        offre.setDateReponse(LocalDateTime.now());

        return offreRepository.save(offre);
    }

    // Répondre à une offre (accepter ou refuser)
    public Offre repondreAOffre(Long offreId, StatutOffre nouveauStatut, String emailAuteur) {
        if (nouveauStatut == StatutOffre.ACCEPTEE) {
            return accepterOffre(offreId, emailAuteur);
        } else if (nouveauStatut == StatutOffre.REFUSEE) {
            return refuserOffre(offreId, emailAuteur);
        } else {
            throw new BusinessException("Statut de réponse invalide");
        }
    }

    // Modifier une offre (tant qu'elle est en attente)
    public Offre modifierOffre(Long offreId, Offre offreModifiee, String emailProposeur) {
        Offre offreExistante = obtenirOffreParId(offreId);

        // Vérifier que l'utilisateur est le proposeur
        verifierAutorisationProposeur(offreExistante, emailProposeur);

        // Vérifier que l'offre peut être modifiée
        if (!offreExistante.peutEtreModifiee()) {
            throw new BusinessException("Cette offre ne peut plus être modifiée");
        }

        // Valider les nouvelles données
        validerOffre(offreModifiee, offreExistante.getAnnonce(), offreExistante.getProposeur());

        // Mettre à jour les champs modifiables
        if (offreModifiee.getMontant() != null) {
            offreExistante.setMontant(offreModifiee.getMontant());
        }
        if (offreModifiee.getMessage() != null) {
            offreExistante.setMessage(offreModifiee.getMessage());
        }

        return offreRepository.save(offreExistante);
    }

    // Supprimer une offre (tant qu'elle est en attente)
    public void supprimerOffre(Long offreId, String emailProposeur) {
        Offre offre = obtenirOffreParId(offreId);

        // Vérifier que l'utilisateur est le proposeur
        verifierAutorisationProposeur(offre, emailProposeur);

        // Vérifier que l'offre peut être supprimée
        if (!offre.peutEtreModifiee()) {
            throw new BusinessException("Cette offre ne peut plus être supprimée");
        }

        offreRepository.delete(offre);
    }

    // Récupérer la meilleure offre pour une annonce
    @Transactional(readOnly = true)
    public Optional<Offre> obtenirMeilleureOffre(Long annonceId) {
        return offreRepository.findMeilleureOffreParAnnonce(annonceId);
    }

    // Recherche multicritères
    @Transactional(readOnly = true)
    public Page<Offre> rechercherOffres(
            Long annonceId,
            Long proposeurId,
            StatutOffre statut,
            Double montantMin,
            Double montantMax,
            Boolean estContreOffre,
            Pageable pageable) {

        return offreRepository.findByFiltres(
                annonceId, proposeurId, statut, montantMin, montantMax, estContreOffre, pageable);
    }

    // Statistiques
    @Transactional(readOnly = true)
    public Long compterOffresParAnnonce(Long annonceId) {
        return offreRepository.countByAnnonceId(annonceId);
    }

    @Transactional(readOnly = true)
    public List<Object[]> obtenirStatistiquesParStatut(String emailAuteur) {
        Utilisateur auteur = utilisateurService.obtenirUtilisateurParEmailObligatoire(emailAuteur);
        return offreRepository.countByStatutParAuteur(auteur.getId());
    }

    @Transactional(readOnly = true)
    public Optional<Double> obtenirMontantMoyenParAnnonce(Long annonceId) {
        return offreRepository.avgMontantByAnnonceId(annonceId);
    }

    @Transactional(readOnly = true)
    public List<Object[]> obtenirStatistiquesParProposeur() {
        return offreRepository.getStatistiquesParProposeur();
    }

    // Vérifier si un utilisateur a déjà fait une offre
    @Transactional(readOnly = true)
    public boolean aDejaFaitOffre(Long annonceId, String emailProposeur) {
        Utilisateur proposeur = utilisateurService.obtenirUtilisateurParEmailObligatoire(emailProposeur);
        return offreRepository.existsByAnnonceIdAndProposeurId(annonceId, proposeur.getId());
    }

    // Récupérer la dernière offre d'un proposeur sur une annonce
    @Transactional(readOnly = true)
    public Optional<Offre> obtenirDerniereOffre(Long annonceId, String emailProposeur) {
        Utilisateur proposeur = utilisateurService.obtenirUtilisateurParEmailObligatoire(emailProposeur);
        return offreRepository.findDerniereOffreParAnnonceEtProposeur(annonceId, proposeur.getId());
    }

    // Nettoyer les offres anciennes refusées
    public void nettoyerOffresAnciennesRefusees(int nombreJours) {
        LocalDateTime dateLimit = LocalDateTime.now().minusDays(nombreJours);
        offreRepository.supprimerOffresAnciennesRefusees(dateLimit);
    }

    // Relancer les offres non répondues
    @Transactional(readOnly = true)
    public List<Offre> obtenirOffresNonRepondues(int nombreJours) {
        LocalDateTime dateLimit = LocalDateTime.now().minusDays(nombreJours);
        return offreRepository.findOffresNonRepondues(dateLimit);
    }

    // Méthodes utilitaires privées
    private void validerOffre(Offre offre, Annonce annonce, Utilisateur proposeur) {
        // Vérifier que l'annonce est disponible
        if (!annonce.getDisponible()) {
            throw new BusinessException("Cette annonce n'est plus disponible");
        }

        // Vérifier que l'utilisateur ne fait pas une offre sur sa propre annonce
        if (annonce.getAuteur().getId().equals(proposeur.getId())) {
            throw new BusinessException("Vous ne pouvez pas faire une offre sur votre propre annonce");
        }

        // Valider le montant
        if (offre.getMontant() == null || offre.getMontant() <= 0) {
            throw new BusinessException("Le montant de l'offre doit être positif");
        }

        // Vérifier que le montant n'est pas trop éloigné du prix demandé (optionnel)
        double pourcentageMax = 0.5; // 50% de différence maximum
        double montantMin = annonce.getPrix() * (1 - pourcentageMax);
        if (offre.getMontant() < montantMin) {
            throw new BusinessException("Le montant de l'offre est trop faible par rapport au prix demandé");
        }
    }

    private void validerContreOffre(Offre contreOffre, Offre offreParent) {
        // Valider le montant
        if (contreOffre.getMontant() == null || contreOffre.getMontant() <= 0) {
            throw new BusinessException("Le montant de la contre-offre doit être positif");
        }

        // La contre-offre doit être différente de l'offre originale
        if (contreOffre.getMontant().equals(offreParent.getMontant())) {
            throw new BusinessException("La contre-offre doit proposer un montant différent");
        }
    }

    private void verifierAutorisationAuteur(Offre offre, String emailAuteur) {
        if (!offre.getAnnonce().getAuteur().getEmail().equals(emailAuteur)) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à répondre à cette offre");
        }
    }

    private void verifierAutorisationProposeur(Offre offre, String emailProposeur) {
        if (!offre.getProposeur().getEmail().equals(emailProposeur)) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à modifier cette offre");
        }
    }
}