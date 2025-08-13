package com.studhelp.StudToSELL.service;


import com.studhelp.StudToSELL.entity.Utilisateur;
import com.studhelp.StudToSELL.entity.enums.Role;
import com.studhelp.StudToSELL.exception.BusinessException;
import com.studhelp.StudToSELL.exception.ResourceNotFoundException;
import com.studhelp.StudToSELL.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UtilisateurService {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Création d'utilisateur
    public Utilisateur creerUtilisateur(Utilisateur utilisateur) {
        // Vérifier si l'email existe déjà
        if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            throw new BusinessException("Un utilisateur avec cet email existe déjà");
        }

        // Chiffrer le mot de passe
        if (utilisateur.getMotDePasse() != null) {
            utilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));
        }

        // Définir un rôle par défaut si non spécifié
        if (utilisateur.getRole() == null) {
            utilisateur.setRole(Role.SIGNED_USER);
        }

        return utilisateurRepository.save(utilisateur);
    }

    // Récupérer tous les utilisateurs
    @Transactional(readOnly = true)
    public List<Utilisateur> obtenirTousLesUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    // Récupérer tous les utilisateurs avec pagination
    @Transactional(readOnly = true)
    public Page<Utilisateur> obtenirTousLesUtilisateurs(Pageable pageable) {
        return utilisateurRepository.findAll(pageable);
    }

    // Récupérer un utilisateur par ID
    @Transactional(readOnly = true)
    public Utilisateur obtenirUtilisateurParId(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "id", id));
    }

    // Récupérer un utilisateur par email
    @Transactional(readOnly = true)
    public Optional<Utilisateur> obtenirUtilisateurParEmail(String email) {
        return utilisateurRepository.findByEmail(email);
    }

    // Récupérer un utilisateur par email (avec exception si non trouvé)
    @Transactional(readOnly = true)
    public Utilisateur obtenirUtilisateurParEmailObligatoire(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "email", email));
    }

    // Modifier un utilisateur
    public Utilisateur modifierUtilisateur(Long id, Utilisateur utilisateurModifie) {
        Utilisateur utilisateurExistant = obtenirUtilisateurParId(id);

        // Vérifier si le nouvel email est déjà utilisé par un autre utilisateur
        if (utilisateurModifie.getEmail() != null &&
                !utilisateurModifie.getEmail().equals(utilisateurExistant.getEmail()) &&
                utilisateurRepository.existsByEmail(utilisateurModifie.getEmail())) {
            throw new BusinessException("Un utilisateur avec cet email existe déjà");
        }

        // Mettre à jour les champs modifiables
        if (utilisateurModifie.getNom() != null) {
            utilisateurExistant.setNom(utilisateurModifie.getNom());
        }
        if (utilisateurModifie.getEmail() != null) {
            utilisateurExistant.setEmail(utilisateurModifie.getEmail());
        }
        if (utilisateurModifie.getTelephone() != null) {
            utilisateurExistant.setTelephone(utilisateurModifie.getTelephone());
        }
        if (utilisateurModifie.getPhotoProfil() != null) {
            utilisateurExistant.setPhotoProfil(utilisateurModifie.getPhotoProfil());
        }

        return utilisateurRepository.save(utilisateurExistant);
    }

    // Modifier le mot de passe
    public void modifierMotDePasse(Long id, String ancienMotDePasse, String nouveauMotDePasse) {
        Utilisateur utilisateur = obtenirUtilisateurParId(id);

        // Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(ancienMotDePasse, utilisateur.getMotDePasse())) {
            throw new BusinessException("L'ancien mot de passe est incorrect");
        }

        // Encoder et sauvegarder le nouveau mot de passe
        utilisateur.setMotDePasse(passwordEncoder.encode(nouveauMotDePasse));
        utilisateurRepository.save(utilisateur);
    }

    // Modifier le rôle (admin uniquement)
    public Utilisateur modifierRole(Long id, Role nouveauRole) {
        Utilisateur utilisateur = obtenirUtilisateurParId(id);
        utilisateur.setRole(nouveauRole);
        return utilisateurRepository.save(utilisateur);
    }

    // Supprimer un utilisateur
    public void supprimerUtilisateur(Long id) {
        Utilisateur utilisateur = obtenirUtilisateurParId(id);

        // Vérifier si l'utilisateur a des annonces actives
        if (!utilisateur.getAnnonces().isEmpty() &&
                utilisateur.getAnnonces().stream().anyMatch(a -> a.getDisponible())) {
            throw new BusinessException("Impossible de supprimer un utilisateur avec des annonces actives");
        }

        utilisateurRepository.delete(utilisateur);
    }

    // Rechercher des utilisateurs par nom
    @Transactional(readOnly = true)
    public List<Utilisateur> rechercherParNom(String nom) {
        return utilisateurRepository.findByNomContainingIgnoreCase(nom);
    }

    // Rechercher des utilisateurs par nom avec pagination
    @Transactional(readOnly = true)
    public Page<Utilisateur> rechercherParNom(String nom, Pageable pageable) {
        return utilisateurRepository.findByNomContainingIgnoreCase(nom, pageable);
    }

    // Récupérer les utilisateurs par rôle
    @Transactional(readOnly = true)
    public List<Utilisateur> obtenirUtilisateursParRole(Role role) {
        return utilisateurRepository.findByRole(role);
    }

    // Récupérer les utilisateurs par rôle avec pagination
    @Transactional(readOnly = true)
    public Page<Utilisateur> obtenirUtilisateursParRole(Role role, Pageable pageable) {
        return utilisateurRepository.findByRole(role, pageable);
    }

    // Récupérer les utilisateurs récents
    @Transactional(readOnly = true)
    public List<Utilisateur> obtenirUtilisateursRecents(int nombreJours) {
        LocalDateTime dateDebut = LocalDateTime.now().minusDays(nombreJours);
        return utilisateurRepository.findUtilisateursRecents(dateDebut);
    }

    // Récupérer les utilisateurs actifs (avec annonces)
    @Transactional(readOnly = true)
    public List<Utilisateur> obtenirUtilisateursActifs() {
        return utilisateurRepository.findUtilisateursActifs();
    }

    // Récupérer les gérants de cités actifs
    @Transactional(readOnly = true)
    public List<Utilisateur> obtenirGerantsActifs() {
        return utilisateurRepository.findGerantsActifs();
    }

    // Recherche multicritères
    @Transactional(readOnly = true)
    public Page<Utilisateur> rechercherUtilisateurs(String nom, String email, Role role, Pageable pageable) {
        return utilisateurRepository.findByMultipleFilters(nom, email, role, pageable);
    }

    // Compter les utilisateurs par rôle
    @Transactional(readOnly = true)
    public Long compterUtilisateursParRole(Role role) {
        return utilisateurRepository.countByRole(role);
    }

    // Vérifier si un email existe
    @Transactional(readOnly = true)
    public boolean emailExiste(String email) {
        return utilisateurRepository.existsByEmail(email);
    }

    // Récupérer un utilisateur avec ses annonces (évite N+1)
    @Transactional(readOnly = true)
    public Optional<Utilisateur> obtenirUtilisateurAvecAnnonces(Long id) {
        return utilisateurRepository.findByIdWithAnnonces(id);
    }

    // Valider le mot de passe
    @Transactional(readOnly = true)
    public boolean validerMotDePasse(String email, String motDePasse) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findByEmail(email);
        return utilisateur.isPresent() &&
                passwordEncoder.matches(motDePasse, utilisateur.get().getMotDePasse());
    }

    // Vérifier les autorisations
    @Transactional(readOnly = true)
    public boolean peutModifierUtilisateur(Long utilisateurId, String emailConnecte) {
        if (emailConnecte == null) return false;

        Utilisateur utilisateurConnecte = obtenirUtilisateurParEmailObligatoire(emailConnecte);
        //System.out.print("\n ratte \n");
        // L'utilisateur peut modifier son propre profil
        if (utilisateurConnecte.getId().equals(utilisateurId)) {
            return true;
        }
        if (utilisateurConnecte.getRole()==Role.ADMIN) {
            //System.out.print("\n "+utilisateurConnecte.getRole()+"\n");
            return true;}

        return false; // Pour l'instant, seul le propriétaire peut modifier
    }

    @Transactional(readOnly = true)
    public boolean peutSupprimerUtilisateur(Long utilisateurId, String emailConnecte) {
        if (emailConnecte == null || utilisateurId == null) {

            return false;
        }

        Utilisateur utilisateurConnecte = obtenirUtilisateurParEmailObligatoire(emailConnecte);
        Optional<Utilisateur> utilisateurASupprimerOpt = utilisateurRepository.findById(utilisateurId);
       // System.out.print("reussite1\n   ");
        // Si l'utilisateur à supprimer n'existe pas
        if (utilisateurASupprimerOpt.isEmpty()) {
            System.out.print("reussite2\n   ");
            return false;
        }

        Utilisateur utilisateurASupprimer = utilisateurASupprimerOpt.get();

       //  1. L'admin peut supprimer n'importe quel utilisateur sauf lui-même
        if (utilisateurConnecte.getRole() == Role.ADMIN) {
            System.out.print("  \n"+utilisateurASupprimer);
            return !utilisateurConnecte.getId().equals(utilisateurId);
        }

        // 2. Un CITE_OWNER peut supprimer les SIGNED_USER mais pas les autres CITE_OWNER ou ADMIN
        if (utilisateurConnecte.getRole() == Role.CITE_OWNER || utilisateurConnecte.getRole()==Role.SIGNED_USER) {
            System.out.print("reussite4");
            return !utilisateurConnecte.getId().equals(utilisateurId);
        }

        // 3. Un utilisateur standard ne peut se supprimer que lui-même
//        if ((utilisateurConnecte.getRole() == Role.SIGNED_USER ||utilisateurASupprimer.getRole()==Role.SIGNED_USER)&&) {
//            System.out.print("reussite5");
//            return !utilisateurConnecte.getId().equals(utilisateurId);
//        }
        return false;
    }
}