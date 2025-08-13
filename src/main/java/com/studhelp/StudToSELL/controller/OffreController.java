package com.studhelp.StudToSELL.controller;


import com.studhelp.StudToSELL.dto.OffreDTO;
import com.studhelp.StudToSELL.dto.request.ContreOffreRequest;
import com.studhelp.StudToSELL.dto.request.OffreModificationRequest;
import com.studhelp.StudToSELL.dto.request.OffreRequest;
import com.studhelp.StudToSELL.entity.Offre;
import com.studhelp.StudToSELL.entity.enums.StatutOffre;
import com.studhelp.StudToSELL.mapper.OffreMapper;
import com.studhelp.StudToSELL.service.EmailService;
import com.studhelp.StudToSELL.service.OffreService;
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

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/offres")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Offres", description = "Gestion des offres et contre-offres")
public class OffreController {

    @Autowired
    private OffreService offreService;

    @Autowired
    private OffreMapper offreMapper;

    @Autowired
    private EmailService emailService;

    @PostMapping
    @Operation(summary = "Faire une offre", description = "Crée une nouvelle offre pour une annonce")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('SIGNED_USER','CITE_OWNER','ADMIN')")
    @ApiResponse(responseCode = "201", description = "Offre créée avec succès")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "403", description = "Non autorisé à faire une offre")
    public ResponseEntity<OffreDTO> creerOffre(
            @Valid @RequestBody OffreRequest request,
            Authentication authentication) {

        Offre offre = offreMapper.toEntity(request);
        Offre offreCree = offreService.creerOffre(offre, request.getAnnonceId(), authentication.getName());

        // Envoyer notification email à l'auteur de l'annonce
        try {
            emailService.notifierNouvelleOffre(
                    offreCree.getAnnonce().getAuteur().getEmail(),
                    offreCree.getAnnonce().getTitre(),
                    offreCree.getMontant()
            );
        } catch (Exception e) {
            // Log l'erreur mais ne pas faire échouer la création de l'offre
            System.err.println("Erreur envoi email notification: \n" + e.getMessage()+"\n");
        }

        OffreDTO dto = offreMapper.toDTO(offreCree);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PostMapping("/{id}/contre-offre")
    @Operation(summary = "Faire une contre-offre", description = "Crée une contre-offre en réponse à une offre")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('SIGNED_USER','CITE_OWNER','ADMIN')")
    public ResponseEntity<OffreDTO> creerContreOffre(
            @PathVariable Long id,
            @Valid @RequestBody ContreOffreRequest request,
            Authentication authentication) {

        Offre contreOffre = new Offre();
        contreOffre.setMontant(request.getMontant());
        contreOffre.setMessage(request.getMessage());

        Offre contreOffreCree = offreService.creerContreOffre(contreOffre, id, authentication.getName());
        OffreDTO dto = offreMapper.toDTO(contreOffreCree);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une offre", description = "Récupère les détails d'une offre")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<OffreDTO> obtenirOffre(@PathVariable Long id) {
        Offre offre = offreService.obtenirOffreAvecDetails(id)
                .orElse(offreService.obtenirOffreParId(id));
        OffreDTO dto = offreMapper.toDTO(offre);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/annonce/{annonceId}")
    @Operation(summary = "Offres d'une annonce", description = "Récupère toutes les offres d'une annonce")
    public ResponseEntity<Page<OffreDTO>> obtenirOffresAnnonce(
            @PathVariable Long annonceId,
            @PageableDefault(size = 10, sort = "dateCreation", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<Offre> offres = offreService.obtenirOffresParAnnonce(annonceId, pageable);
        Page<OffreDTO> dtos = offres.map(offreMapper::toDTO);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/mes-offres")
    @Operation(summary = "Mes offres envoyées", description = "Récupère les offres envoyées par l'utilisateur connecté")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Page<OffreDTO>> obtenirMesOffres(
            Authentication authentication,
            @PageableDefault(size = 10, sort = "dateCreation", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<Offre> offres = offreService.obtenirOffresEnvoyees(authentication.getName(), pageable);
        Page<OffreDTO> dtos = offres.map(offreMapper::toDTO);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/recues")
    @Operation(summary = "Offres reçues", description = "Récupère les offres reçues par l'utilisateur connecté")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Page<OffreDTO>> obtenirOffresRecues(
            Authentication authentication,
            @PageableDefault(size = 10, sort = "dateCreation", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<Offre> offres = offreService.obtenirOffresRecues(authentication.getName(), pageable);
        Page<OffreDTO> dtos = offres.map(offreMapper::toDTO);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/en-attente")
    @Operation(summary = "Offres en attente", description = "Récupère les offres en attente de réponse")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<OffreDTO>> obtenirOffresEnAttente(Authentication authentication) {
        List<Offre> offres = offreService.obtenirOffresEnAttente(authentication.getName());
        List<OffreDTO> dtos = offres.stream()
                .map(offreMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}/contre-offres")
    @Operation(summary = "Contre-offres", description = "Récupère les contre-offres d'une offre")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<OffreDTO>> obtenirContreOffres(@PathVariable Long id) {
        List<Offre> contreOffres = offreService.obtenirContreOffres(id);
        List<OffreDTO> dtos = contreOffres.stream()
                .map(offreMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{id}/accepter")
    @Operation(summary = "Accepter une offre", description = "Accepte une offre (auteur de l'annonce uniquement)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<OffreDTO> accepterOffre(
            @PathVariable Long id,
            Authentication authentication) {

        Offre offre = offreService.accepterOffre(id, authentication.getName());

        // Envoyer notification email au proposeur
        try {
            emailService.notifierReponseOffre(
                    offre.getProposeur().getEmail(),
                    offre.getAnnonce().getTitre(),
                    "acceptée"
            );
        } catch (Exception e) {
            System.err.println("Erreur envoi email notification: " + e.getMessage());
        }

        OffreDTO dto = offreMapper.toDTO(offre);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}/refuser")
    @Operation(summary = "Refuser une offre", description = "Refuse une offre (auteur de l'annonce uniquement)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<OffreDTO> refuserOffre(
            @PathVariable Long id,
            Authentication authentication) {

        Offre offre = offreService.refuserOffre(id, authentication.getName());

        // Envoyer notification email au proposeur
        try {
            emailService.notifierReponseOffre(
                    offre.getProposeur().getEmail(),
                    offre.getAnnonce().getTitre(),
                    "refusée"
            );
        } catch (Exception e) {
            System.err.println("Erreur envoi email notification: " + e.getMessage());
        }

        OffreDTO dto = offreMapper.toDTO(offre);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}/repondre")
    @Operation(summary = "Répondre à une offre", description = "Répond à une offre (accepter/refuser)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<OffreDTO> repondreAOffre(
            @PathVariable Long id,
            @Parameter(description = "Nouveau statut (ACCEPTEE ou REFUSEE)") @RequestParam StatutOffre statut,
            Authentication authentication) {

        Offre offre = offreService.repondreAOffre(id, statut, authentication.getName());

        // Envoyer notification email
        try {
            String statutText = statut == StatutOffre.ACCEPTEE ? "acceptée" : "refusée";
            emailService.notifierReponseOffre(
                    offre.getProposeur().getEmail(),
                    offre.getAnnonce().getTitre(),
                    statutText
            );
        } catch (Exception e) {
            System.err.println("Erreur envoi email notification: " + e.getMessage());
        }

        OffreDTO dto = offreMapper.toDTO(offre);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une offre", description = "Modifie une offre en attente")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<OffreDTO> modifierOffre(
            @PathVariable Long id,
            @Valid @RequestBody OffreModificationRequest request,
            Authentication authentication) {

        Offre offreModifiee = new Offre();
        offreModifiee.setMontant(request.getMontant());
        offreModifiee.setMessage(request.getMessage());

        Offre offre = offreService.modifierOffre(id, offreModifiee, authentication.getName());
        OffreDTO dto = offreMapper.toDTO(offre);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une offre", description = "Supprime une offre en attente")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> supprimerOffre(
            @PathVariable Long id,
            Authentication authentication) {

        offreService.supprimerOffre(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/rechercher")
    @Operation(summary = "Rechercher des offres", description = "Recherche des offres avec filtres")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<OffreDTO>> rechercherOffres(
            @RequestParam(required = false) Long annonceId,
            @RequestParam(required = false) Long proposeurId,
            @RequestParam(required = false) StatutOffre statut,
            @RequestParam(required = false) Double montantMin,
            @RequestParam(required = false) Double montantMax,
            @RequestParam(required = false) Boolean estContreOffre,
            @PageableDefault(size = 10, sort = "dateCreation", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<Offre> offres = offreService.rechercherOffres(
                annonceId, proposeurId, statut, montantMin, montantMax, estContreOffre, pageable);
        Page<OffreDTO> dtos = offres.map(offreMapper::toDTO);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/annonce/{annonceId}/meilleure")
    @Operation(summary = "Meilleure offre", description = "Récupère la meilleure offre pour une annonce")
    public ResponseEntity<OffreDTO> obtenirMeilleureOffre(@PathVariable Long annonceId) {
        Optional<Offre> meilleureOffre = offreService.obtenirMeilleureOffre(annonceId);
        return meilleureOffre
                .map(offre -> ResponseEntity.ok(offreMapper.toDTO(offre)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/annonce/{annonceId}/statistiques")
    @Operation(summary = "Statistiques des offres", description = "Statistiques des offres pour une annonce")
    public ResponseEntity<Map<String, Object>> obtenirStatistiquesAnnonce(@PathVariable Long annonceId) {
        Map<String, Object> stats = new HashMap<>();

        stats.put("nombreTotal", offreService.compterOffresParAnnonce(annonceId));

        Optional<Double> montantMoyen = offreService.obtenirMontantMoyenParAnnonce(annonceId);
        stats.put("montantMoyen", montantMoyen.orElse(0.0));

        Optional<Offre> meilleureOffre = offreService.obtenirMeilleureOffre(annonceId);
        stats.put("meilleureOffre", meilleureOffre.map(Offre::getMontant).orElse(0.0));

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/mes-statistiques")
    @Operation(summary = "Mes statistiques", description = "Statistiques des offres de l'utilisateur connecté")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Map<String, Object>> obtenirMesStatistiques(Authentication authentication) {
        List<Object[]> statsParStatut = offreService.obtenirStatistiquesParStatut(authentication.getName());

        Map<String, Long> compteurParStatut = new HashMap<>();
        for (Object[] stat : statsParStatut) {
            compteurParStatut.put(stat[0].toString(), (Long) stat[1]);
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("parStatut", compteurParStatut);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/statistiques/globales")
    @Operation(summary = "Statistiques globales", description = "Statistiques générales des offres")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> obtenirStatistiquesGlobales() {
        List<Object[]> statsParProposeur = offreService.obtenirStatistiquesParProposeur();

        Map<String, Object> stats = new HashMap<>();

        // Top 10 des proposeurs les plus actifs
        List<Map<String, Object>> topProposeurs = new ArrayList<>();
        int count = 0;
        for (Object[] stat : statsParProposeur) {
            if (count++ >= 10) break;

            Map<String, Object> proposeur = new HashMap<>();
            proposeur.put("nom", stat[0]);
            proposeur.put("nombreOffres", stat[1]);
            proposeur.put("montantMoyen", stat[2]);
            topProposeurs.add(proposeur);
        }

        stats.put("topProposeurs", topProposeurs);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/verification/{annonceId}")
    @Operation(summary = "Vérifier offre existante", description = "Vérifie si l'utilisateur a déjà fait une offre")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Map<String, Object>> verifierOffreExistante(
            @PathVariable Long annonceId,
            Authentication authentication) {

        boolean aDejaFaitOffre = offreService.aDejaFaitOffre(annonceId, authentication.getName());
        Optional<Offre> derniereOffre = offreService.obtenirDerniereOffre(annonceId, authentication.getName());

        Map<String, Object> resultat = new HashMap<>();
        resultat.put("aDejaFaitOffre", aDejaFaitOffre);
        resultat.put("derniereOffre", derniereOffre.map(offreMapper::toDTO).orElse(null));

        return ResponseEntity.ok(resultat);
    }

    @PostMapping("/nettoyer/anciennes")
    @Operation(summary = "Nettoyer offres anciennes", description = "Supprime les offres refusées anciennes")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> nettoyerOffresAnciennes(
            @RequestParam(defaultValue = "90") int nombreJours) {

        offreService.nettoyerOffresAnciennesRefusees(nombreJours);

        Map<String, String> resultat = new HashMap<>();
        resultat.put("message", "Nettoyage des offres anciennes effectué avec succès");
        return ResponseEntity.ok(resultat);
    }

    @GetMapping("/non-repondues")
    @Operation(summary = "Offres non répondues", description = "Récupère les offres non répondues depuis X jours")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OffreDTO>> obtenirOffresNonRepondues(
            @RequestParam(defaultValue = "7") int nombreJours) {

        List<Offre> offres = offreService.obtenirOffresNonRepondues(nombreJours);
        List<OffreDTO> dtos = offres.stream()
                .map(offreMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
}