package com.studhelp.StudToSELL.controller;

import com.studhelp.StudToSELL.dto.ImageDTO;
import com.studhelp.StudToSELL.entity.Image;
import com.studhelp.StudToSELL.mapper.ImageMapper;
import com.studhelp.StudToSELL.service.ImageService;
import io.jsonwebtoken.io.IOException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/images")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Images", description = "Gestion des images des annonces")
public class ImageController {

    @Autowired
    private ImageService imageService;

    @Autowired
    private ImageMapper imageMapper;

    @PostMapping("/upload")
    public ResponseEntity<?> uploaderImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("annonceId") Long annonceId,
            @RequestParam(required = false)
            @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères") String description) {

        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity
                        .badRequest()
                        .body(Map.of("error", "Le fichier est requis."));
            }

            Image image = imageService.uploaderImage(file, annonceId, description);
            ImageDTO dto = imageMapper.toDTO(image);
            return ResponseEntity.status(HttpStatus.CREATED).body(dto);

        } catch (EntityNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Annonce introuvable."));
        } catch (IOException e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors du traitement du fichier."));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur inattendue : " + e.getMessage()));
        }
    }


    @PostMapping("/upload-multiple")
    @Operation(summary = "Uploader plusieurs images", description = "Upload plusieurs images pour une annonce")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('SIGNED_USER','CITE_OWNER','ADMIN')")
    public ResponseEntity<List<ImageDTO>> uploaderPlusieursImages(
            @Parameter(description = "Fichiers images à uploader") @RequestParam("files") MultipartFile[] files,
            @Parameter(description = "ID de l'annonce") @RequestParam("annonceId") Long annonceId,
            @Parameter(description = "Descriptions des images") @RequestParam(required = false) List<String> descriptions) {

        if (files.length > 10) {
            throw new IllegalArgumentException("Maximum 10 images par upload");
        }

        List<ImageDTO> imagesUploadees = new ArrayList<>();

        for (int i = 0; i < files.length; i++) {
            MultipartFile file = files[i];
            String description = (descriptions != null && i < descriptions.size()) ? descriptions.get(i) : null;

            Image image = imageService.uploaderImage(file, annonceId, description);
            ImageDTO dto = imageMapper.toDTO(image);
            imagesUploadees.add(dto);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(imagesUploadees);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une image", description = "Récupère le contenu binaire d'une image")
    @ApiResponse(responseCode = "200", description = "Image récupérée avec succès")
    @ApiResponse(responseCode = "404", description = "Image non trouvée")
    public ResponseEntity<byte[]> obtenirImage(@PathVariable Long id) {
        Image image = imageService.obtenirImageParId(id);
        byte[] contenu = imageService.obtenirContenuImage(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(image.getTypeContenu()));
        headers.setContentLength(contenu.length);
        headers.setCacheControl("public, max-age=31536000"); // Cache 1 an

        return new ResponseEntity<>(contenu, headers, HttpStatus.OK);
    }

    @GetMapping("/{id}/info")
    @Operation(summary = "Informations d'une image", description = "Récupère les métadonnées d'une image")
    public ResponseEntity<ImageDTO> obtenirInfoImage(@PathVariable Long id) {
        Image image = imageService.obtenirImageParId(id);
        ImageDTO dto = imageMapper.toDTO(image);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/annonce/{annonceId}")
    @Operation(summary = "Images d'une annonce", description = "Récupère toutes les images d'une annonce")
    public ResponseEntity<List<ImageDTO>> obtenirImagesAnnonce(@PathVariable Long annonceId) {
        List<Image> images = imageService.obtenirImagesParAnnonce(annonceId);
        List<ImageDTO> dtos = images.stream()
                .map(imageMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/annonce/{annonceId}/principale")
    @Operation(summary = "Image principale", description = "Récupère l'image principale d'une annonce")
    public ResponseEntity<ImageDTO> obtenirImagePrincipale(@PathVariable Long annonceId) {
        return imageService.obtenirImagePrincipale(annonceId)
                .map(image -> ResponseEntity.ok(imageMapper.toDTO(image)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/description")
    @Operation(summary = "Modifier la description", description = "Modifie la description d'une image")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ImageDTO> modifierDescription(
            @PathVariable Long id,
            @RequestBody @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
            String nouvelleDescription,
            Authentication authentication) {

        Image image = imageService.modifierDescriptionImage(id, nouvelleDescription, authentication.getName());
        ImageDTO dto = imageMapper.toDTO(image);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}/principale")
    @Operation(summary = "Définir comme principale", description = "Définit une image comme image principale de l'annonce")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> definirImagePrincipale(
            @PathVariable Long id,
            Authentication authentication) {

        imageService.definirImagePrincipale(id, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une image", description = "Supprime définitivement une image")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> supprimerImage(
            @PathVariable Long id,
            Authentication authentication) {

        imageService.supprimerImage(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/annonce/{annonceId}")
    @Operation(summary = "Supprimer toutes les images", description = "Supprime toutes les images d'une annonce")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("@annonceService.peutModifierAnnonce(#annonceId, authentication.name)")
    public ResponseEntity<Void> supprimerToutesLesImages(@PathVariable Long annonceId) {
        imageService.supprimerToutesLesImagesAnnonce(annonceId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/type/{typeContenu}")
    @Operation(summary = "Images par type", description = "Récupère les images par type de contenu")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ImageDTO>> obtenirImagesParType(@PathVariable String typeContenu) {
        List<Image> images = imageService.obtenirImagesParType(typeContenu);
        List<ImageDTO> dtos = images.stream()
                .map(imageMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/recentes")
    @Operation(summary = "Images récentes", description = "Récupère les images uploadées récemment")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ImageDTO>> obtenirImagesRecentes(
            @RequestParam(defaultValue = "7") int nombreJours) {

        List<Image> images = imageService.obtenirImagesRecentes(nombreJours);
        List<ImageDTO> dtos = images.stream()
                .map(imageMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/statistiques")
    @Operation(summary = "Statistiques des images", description = "Récupère les statistiques des images")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> obtenirStatistiques() {
        Map<String, Object> stats = new HashMap<>();

        // Statistiques par type de contenu
        List<Object[]> statsParType = imageService.obtenirStatistiquesParType();
        Map<String, Object> parType = new HashMap<>();

        for (Object[] stat : statsParType) {
            Map<String, Object> typeStats = new HashMap<>();
            typeStats.put("nombre", stat[1]);
            typeStats.put("tailleMoyenne", stat[2]);
            parType.put(stat[0].toString(), typeStats);
        }

        stats.put("parType", parType);

        return ResponseEntity.ok(stats);
    }

    @PostMapping("/nettoyer/orphelines")
    @Operation(summary = "Nettoyer images orphelines", description = "Supprime les images sans annonce associée")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> nettoyerImagesOrphelines() {
        imageService.nettoyerImagesOrphelines();

        Map<String, String> resultat = new HashMap<>();
        resultat.put("message", "Nettoyage des images orphelines effectué avec succès");
        return ResponseEntity.ok(resultat);
    }

    @PostMapping("/nettoyer/anciennes")
    @Operation(summary = "Nettoyer images anciennes", description = "Supprime les images anciennes")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> nettoyerImagesAnciennes(
            @RequestParam(defaultValue = "365") int nombreJours) {

        imageService.nettoyerImagesAnciennes(nombreJours);

        Map<String, String> resultat = new HashMap<>();
        resultat.put("message", "Nettoyage des images anciennes effectué avec succès");
        return ResponseEntity.ok(resultat);
    }

    @GetMapping("/annonce/{annonceId}/taille-totale")
    @Operation(summary = "Taille totale des images", description = "Calcule la taille totale des images d'une annonce")
    public ResponseEntity<Map<String, Object>> calculerTailleTotale(@PathVariable Long annonceId) {
        Long tailleTotale = imageService.calculerTailleTotaleAnnonce(annonceId);

        Map<String, Object> resultat = new HashMap<>();
        resultat.put("annonceId", annonceId);
        resultat.put("tailleTotaleOctets", tailleTotale);
        resultat.put("tailleTotaleMB", tailleTotale / (1024.0 * 1024.0));

        return ResponseEntity.ok(resultat);
    }
}