package com.studhelp.StudToSELL.controller;

import com.studhelp.StudToSELL.dto.AnnonceDTO;
import com.studhelp.StudToSELL.dto.request.AnnonceRequest;
import com.studhelp.StudToSELL.entity.Annonce;
import com.studhelp.StudToSELL.entity.Utilisateur;
import com.studhelp.StudToSELL.entity.enums.TypeAnnonce;
import com.studhelp.StudToSELL.mapper.AnnonceMapper;
import com.studhelp.StudToSELL.service.AnnonceService;
import com.studhelp.StudToSELL.service.UtilisateurService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/annonces")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Annonces", description = "Gestion des annonces de logement")
public class AnnonceController {

    @Autowired
    private AnnonceService annonceService;
    @Autowired
    private UtilisateurService utilisateurService;
    @Autowired
    private AnnonceMapper annonceMapper;

    @PostMapping
    @Operation(summary = "Créer une annonce", description = "Crée une nouvelle annonce de logement")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('SIGNED_USER','CITE_OWNER','ADMIN')")
    @ApiResponse(responseCode = "201", description = "Annonce créée avec succès")
    public ResponseEntity<AnnonceDTO> creerAnnonce(
            @Valid @RequestBody AnnonceRequest request,
            Authentication authentication) {

        Annonce annonce = annonceMapper.toEntity(request);
        Annonce annonceCree = annonceService.creerAnnonce(annonce, authentication.getName());
        AnnonceDTO dto = annonceMapper.toDTO(annonceCree);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping
    @Operation(summary = "Lister les annonces", description = "Récupère la liste paginée des annonces disponibles")
    public ResponseEntity<Page<AnnonceDTO>> obtenirAnnonces(
            @PageableDefault(size = 12, sort = "datePublication", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<Annonce> annonces = annonceService.obtenirAnnoncesDisponibles(pageable);
        Page<AnnonceDTO> dtos = annonces.map(annonceMapper::toDTO);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/rechercher")
    @Operation(summary = "Rechercher des annonces", description = "Recherche des annonces avec filtres multiples")
    public ResponseEntity<Page<AnnonceDTO>> rechercherAnnonces(
            @Parameter(description = "Ville de recherche") @RequestParam(required = false) String ville,
            @Parameter(description = "Type d'annonce") @RequestParam(required = false) TypeAnnonce type,
            @Parameter(description = "Prix minimum") @RequestParam(required = false) Double prixMin,
            @Parameter(description = "Prix maximum") @RequestParam(required = false) Double prixMax,
            @Parameter(description = "Nombre minimum de chambres") @RequestParam(required = false) Integer nombreChambres,
            @Parameter(description = "Logement meublé") @RequestParam(required = false) Boolean meuble,
            @Parameter(description = "Animaux autorisés") @RequestParam(required = false) Boolean animauxAutorises,
            @Parameter(description = "Parking disponible") @RequestParam(required = false) Boolean parkingDisponible,
            @Parameter(description = "Surface minimum en m²") @RequestParam(required = false) Double surfaceMin,
            @Parameter(description = "Recherche textuelle") @RequestParam(required = false) String motCle,
            @PageableDefault(size = 12, sort = "datePublication", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<Annonce> annonces;

        if (motCle != null && !motCle.trim().isEmpty()) {
            annonces = annonceService.rechercherParMotCle(motCle, pageable);
        } else {
            annonces = annonceService.rechercherAnnonces(
                    ville, type, prixMin, prixMax, nombreChambres,
                    meuble, animauxAutorises, parkingDisponible, surfaceMin, pageable);
        }

        Page<AnnonceDTO> dtos = annonces.map(annonceMapper::toDTO);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une annonce", description = "Récupère les détails complets d'une annonce")
    public ResponseEntity<AnnonceDTO> obtenirAnnonce(@PathVariable Long id) {
        Annonce annonce = annonceService.obtenirAnnonceComplete(id)
                .orElse(annonceService.obtenirAnnonceParId(id));
        AnnonceDTO dto = annonceMapper.toDTO(annonce);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{id}/similaires")
    @Operation(summary = "Annonces similaires", description = "Récupère des annonces similaires à celle spécifiée")
    public ResponseEntity<List<AnnonceDTO>> obtenirAnnoncesSimilaires(
            @PathVariable Long id,
            @RequestParam(defaultValue = "5") int limite) {

        List<Annonce> annonces = annonceService.obtenirAnnoncesSimilaires(id, limite);
        List<AnnonceDTO> dtos = annonces.stream()
                .map(annonceMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Annonces par type", description = "Récupère les annonces d'un type spécifique")
    public ResponseEntity<Page<AnnonceDTO>> obtenirAnnoncesParType(
            @PathVariable TypeAnnonce type,
            @PageableDefault(size = 12, sort = "datePublication", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<Annonce> annonces = annonceService.obtenirAnnoncesParType(type, pageable);
        Page<AnnonceDTO> dtos = annonces.map(annonceMapper::toDTO);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/ville/{ville}")
    @Operation(summary = "Annonces par ville", description = "Récupère les annonces d'une ville")
    public ResponseEntity<Page<AnnonceDTO>> obtenirAnnoncesParVille(
            @PathVariable String ville,
            @PageableDefault(size = 12, sort = "datePublication", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<Annonce> annonces = annonceService.rechercherParVille(ville, pageable);
        Page<AnnonceDTO> dtos = annonces.map(annonceMapper::toDTO);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/populaires")
    @Operation(summary = "Annonces populaires", description = "Récupère les annonces les plus populaires (avec le plus d'offres)")
    public ResponseEntity<Page<AnnonceDTO>> obtenirAnnoncesPopulaires(
            @PageableDefault(size = 12) Pageable pageable) {

        Page<Annonce> annonces = annonceService.obtenirAnnoncesPopulaires(pageable);
        Page<AnnonceDTO> dtos = annonces.map(annonceMapper::toDTO);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/recentes")
    @Operation(summary = "Annonces récentes", description = "Récupère les annonces publiées récemment")
    public ResponseEntity<List<AnnonceDTO>> obtenirAnnoncesRecentes(
            @RequestParam(defaultValue = "7") int nombreJours) {

        List<Annonce> annonces = annonceService.obtenirAnnoncesRecentes(nombreJours);
        List<AnnonceDTO> dtos = annonces.stream()
                .map(annonceMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/mes-annonces")
    @Operation(summary = "Mes annonces", description = "Récupère les annonces de l'utilisateur connecté")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Page<AnnonceDTO>> obtenirMesAnnonces(
            Authentication authentication,
            @PageableDefault(size = 10, sort = "datePublication", direction = Sort.Direction.DESC) Pageable pageable) {

        Utilisateur utilisateur = utilisateurService.obtenirUtilisateurParEmailObligatoire(authentication.getName());
        Page<Annonce> annonces = annonceService.obtenirAnnoncesParAuteur(utilisateur.getId(), pageable);
        Page<AnnonceDTO> dtos = annonces.map(annonceMapper::toDTO);
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une annonce", description = "Modifie les informations d'une annonce")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("@annonceService.peutModifierAnnonce(#id, authentication.name)")
    public ResponseEntity<AnnonceDTO> modifierAnnonce(
            @PathVariable Long id,
            @Valid @RequestBody AnnonceRequest request,
            Authentication authentication) {

        Annonce annonceModifiee = annonceMapper.toEntity(request);
        Annonce annonce = annonceService.modifierAnnonce(id, annonceModifiee, authentication.getName());
        AnnonceDTO dto = annonceMapper.toDTO(annonce);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}/disponibilite")
    @Operation(summary = "Changer la disponibilité", description = "Marque une annonce comme disponible ou indisponible")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("@annonceService.peutModifierAnnonce(#id, authentication.name)")
    public ResponseEntity<AnnonceDTO> changerDisponibilite(
            @PathVariable Long id,
            @RequestParam boolean disponible,
            Authentication authentication) {

        if (disponible) {
            Annonce annonce = annonceService.marquerDisponible(id, authentication.getName());
            AnnonceDTO dto = annonceMapper.toDTO(annonce);
            return ResponseEntity.ok(dto);
        } else {
            annonceService.marquerIndisponible(id, authentication.getName());
            Annonce annonce = annonceService.obtenirAnnonceParId(id);
            AnnonceDTO dto = annonceMapper.toDTO(annonce);
            return ResponseEntity.ok(dto);
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une annonce", description = "Supprime définitivement une annonce")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("@annonceService.peutModifierAnnonce(#id, authentication.name)")
    public ResponseEntity<Void> supprimerAnnonce(
            @PathVariable Long id,
            Authentication authentication) {

        annonceService.supprimerAnnonce(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistiques")
    @Operation(summary = "Statistiques des annonces", description = "Récupère les statistiques générales des annonces")
    public ResponseEntity<Map<String, Object>> obtenirStatistiques() {
        Map<String, Object> stats = new HashMap<>();

        // Statistiques par type
        List<Object[]> statsParType = annonceService.obtenirStatistiquesParType();
        Map<String, Long> compteurParType = new HashMap<>();
        for (Object[] stat : statsParType) {
            compteurParType.put(stat[0].toString(), (Long) stat[1]);
        }
        stats.put("parType", compteurParType);

        // Statistiques par ville (top 10)
        List<Object[]> statsParVille = annonceService.obtenirStatistiquesParVille();
        Map<String, Long> compteurParVille = new HashMap<>();
        int count = 0;
        for (Object[] stat : statsParVille) {
            if (count++ >= 10) break;
            compteurParVille.put(stat[0].toString(), (Long) stat[1]);
        }
        stats.put("parVille", compteurParVille);

        // Prix moyens par type
        List<Object[]> prixMoyenParType = annonceService.obtenirPrixMoyenParType();
        Map<String, Double> prixMoyens = new HashMap<>();
        for (Object[] stat : prixMoyenParType) {
            prixMoyens.put(stat[0].toString(), (Double) stat[1]);
        }
        stats.put("prixMoyenParType", prixMoyens);

        return ResponseEntity.ok(stats);
    }
}