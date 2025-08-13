package com.studhelp.StudToSELL.controller;

import com.studhelp.StudToSELL.dto.UtilisateurDTO;
import com.studhelp.StudToSELL.dto.request.UtilisateurRequest;
import com.studhelp.StudToSELL.entity.Utilisateur;
import com.studhelp.StudToSELL.entity.enums.Role;
import com.studhelp.StudToSELL.mapper.UtilisateurMapper;
import com.studhelp.StudToSELL.service.UtilisateurService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/utilisateurs")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Utilisateurs", description = "Gestion des utilisateurs")
public class UtilisateurController {

    @Autowired
    private UtilisateurService utilisateurService;

    @Autowired
    private UtilisateurMapper utilisateurMapper;

    @PostMapping
    @Operation(summary = "Créer un utilisateur", description = "Crée un nouveau compte utilisateur")
    @ApiResponse(responseCode = "201", description = "Utilisateur créé avec succès")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    public ResponseEntity<UtilisateurDTO> creerUtilisateur(@Valid @RequestBody UtilisateurRequest request) {
        Utilisateur utilisateur = utilisateurMapper.toEntity(request);
        Utilisateur utilisateurCree = utilisateurService.creerUtilisateur(utilisateur);
        UtilisateurDTO dto = utilisateurMapper.toDTO(utilisateurCree);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping
    @Operation(summary = "Lister les utilisateurs", description = "Récupère la liste paginée des utilisateurs")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('CITE_OWNER','SIGNED_USER')")
    public ResponseEntity<Page<UtilisateurDTO>> obtenirUtilisateurs(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Role role) {

        Page<Utilisateur> utilisateurs;
        if (nom != null || email != null || role != null) {
            utilisateurs = utilisateurService.rechercherUtilisateurs(nom, email, role, pageable);
        } else {
            utilisateurs = utilisateurService.obtenirTousLesUtilisateurs(pageable);
        }

        Page<UtilisateurDTO> dtos = utilisateurs.map(utilisateurMapper::toDTO);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un utilisateur", description = "Récupère les détails d'un utilisateur par son ID")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UtilisateurDTO> obtenirUtilisateur(@PathVariable Long id) {
        Utilisateur utilisateur = utilisateurService.obtenirUtilisateurParId(id);
        UtilisateurDTO dto = utilisateurMapper.toDTO(utilisateur);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/profil")
    @Operation(summary = "Récupérer son profil", description = "Récupère le profil de l'utilisateur connecté")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UtilisateurDTO> obtenirMonProfil(Authentication authentication) {
        Utilisateur utilisateur = utilisateurService.obtenirUtilisateurParEmailObligatoire(authentication.getName());
        UtilisateurDTO dto = utilisateurMapper.toDTO(utilisateur);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un utilisateur", description = "Modifie les informations d'un utilisateur")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("@utilisateurService.peutModifierUtilisateur(#id, authentication.name)")
    public ResponseEntity<UtilisateurDTO> modifierUtilisateur(
            @PathVariable Long id,
            @Valid @RequestBody UtilisateurRequest request) {

        Utilisateur utilisateurModifie = utilisateurMapper.toEntity(request);
        Utilisateur utilisateur = utilisateurService.modifierUtilisateur(id, utilisateurModifie);
        UtilisateurDTO dto = utilisateurMapper.toDTO(utilisateur);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}/mot-de-passe")
    @Operation(summary = "Changer le mot de passe", description = "Change le mot de passe d'un utilisateur")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("@utilisateurService.peutModifierUtilisateur(#id, authentication.name)")
    public ResponseEntity<Void> changerMotDePasse(
            @PathVariable Long id,
            @RequestBody @Valid MotDePasseRequest request) {

        utilisateurService.modifierMotDePasse(id, request.getAncienMotDePasse(), request.getNouveauMotDePasse());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/role")
    @Operation(summary = "Modifier le rôle", description = "Modifie le rôle d'un utilisateur (admin uniquement)")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UtilisateurDTO> modifierRole(
            @PathVariable Long id,
            @RequestParam Role nouveauRole) {

        Utilisateur utilisateur = utilisateurService.modifierRole(id, nouveauRole);
        UtilisateurDTO dto = utilisateurMapper.toDTO(utilisateur);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un utilisateur", description = "Supprime un compte utilisateur")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("@utilisateurService.peutSupprimerUtilisateur(#id, authentication.name)")
    public ResponseEntity<Void> supprimerUtilisateur(@PathVariable Long id) {
        utilisateurService.supprimerUtilisateur(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/rechercher")
    @Operation(summary = "Rechercher des utilisateurs", description = "Recherche des utilisateurs par nom")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<UtilisateurDTO>> rechercherUtilisateurs(
            @RequestParam String nom,
            @PageableDefault(size = 10) Pageable pageable) {

        Page<Utilisateur> utilisateurs = utilisateurService.rechercherParNom(nom, pageable);
        List<UtilisateurDTO> dtos = utilisateurs.getContent().stream()
                .map(utilisateurMapper::toDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/role/{role}")
    @Operation(summary = "Utilisateurs par rôle", description = "Récupère les utilisateurs ayant un rôle spécifique")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Page<UtilisateurDTO>> obtenirUtilisateursParRole(
            @PathVariable Role role,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<Utilisateur> utilisateurs = utilisateurService.obtenirUtilisateursParRole(role, pageable);
        Page<UtilisateurDTO> dtos = utilisateurs.map(utilisateurMapper::toDTO);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/statistiques")
    @Operation(summary = "Statistiques utilisateurs", description = "Récupère les statistiques des utilisateurs")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> obtenirStatistiques() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUtilisateurs", utilisateurService.obtenirTousLesUtilisateurs().size());
        stats.put("utilisateursSignedUser", utilisateurService.compterUtilisateursParRole(Role.SIGNED_USER));
        stats.put("utilisateursCiteOwner", utilisateurService.compterUtilisateursParRole(Role.CITE_OWNER));
        stats.put("utilisateursActifs", utilisateurService.obtenirUtilisateursActifs().size());

        return ResponseEntity.ok(stats);
    }
}

// Classe pour la requête de changement de mot de passe
class MotDePasseRequest {
    @NotBlank(message = "L'ancien mot de passe est obligatoire")
    private String ancienMotDePasse;

    @NotBlank(message = "Le nouveau mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    private String nouveauMotDePasse;

    public String getAncienMotDePasse() { return ancienMotDePasse; }
    public void setAncienMotDePasse(String ancienMotDePasse) { this.ancienMotDePasse = ancienMotDePasse; }

    public String getNouveauMotDePasse() { return nouveauMotDePasse; }
    public void setNouveauMotDePasse(String nouveauMotDePasse) { this.nouveauMotDePasse = nouveauMotDePasse; }
}
