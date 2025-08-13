package com.studhelp.StudToSELL.service;

import com.studhelp.StudToSELL.entity.Annonce;
import com.studhelp.StudToSELL.entity.Image;
import com.studhelp.StudToSELL.exception.BusinessException;
import com.studhelp.StudToSELL.exception.ResourceNotFoundException;
import com.studhelp.StudToSELL.repository.ImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class ImageService {

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private AnnonceService annonceService;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Value("${app.upload.max-size:10485760}") // 10MB par défaut
    private long maxFileSize;

    private static final List<String> TYPES_AUTORISES = List.of(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );

    // Uploader une image
    public Image uploaderImage(MultipartFile file, Long annonceId, String description) {
        // Valider le fichier
        validerFichier(file);

        // Récupérer l'annonce
        Annonce annonce = annonceService.obtenirAnnonceParId(annonceId);

        // Vérifier le nombre d'images existantes
        long nombreImages = imageRepository.countByAnnonceId(annonceId);
        if (nombreImages >= 10) { // Limite de 10 images par annonce
            throw new BusinessException("Nombre maximum d'images atteint pour cette annonce (10)");
        }

        try {
            // Créer le répertoire s'il n'existe pas
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Générer un nom de fichier unique
            String nomFichierOriginal = file.getOriginalFilename();
            String extension = nomFichierOriginal.substring(nomFichierOriginal.lastIndexOf("."));
            String nomFichierUnique = UUID.randomUUID().toString() + extension;

            // Chemin complet du fichier
            Path cheminFichier = uploadPath.resolve(nomFichierUnique);

            // Sauvegarder le fichier
            Files.copy(file.getInputStream(), cheminFichier);

            // Créer l'entité Image
            Image image = new Image();
            image.setNomFichier(nomFichierOriginal);
            image.setCheminFichier(cheminFichier.toString());
            image.setTypeContenu(file.getContentType());
            image.setTaille(file.getSize());
            image.setDescription(description);
            image.setAnnonce(annonce);

            // Définir comme image principale si c'est la première
            if (nombreImages == 0) {
                image.setEstPrincipale(true);
            }

            return imageRepository.save(image);

        } catch (IOException e) {
            throw new BusinessException("Erreur lors de l'upload du fichier: " + e.getMessage());
        }
    }

    // Récupérer une image par ID
    @Transactional(readOnly = true)
    public Image obtenirImageParId(Long id) {
        return imageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Image", "id", id));
    }

    // Récupérer les images d'une annonce
    @Transactional(readOnly = true)
    public List<Image> obtenirImagesParAnnonce(Long annonceId) {
        return imageRepository.findByAnnonceIdOrderByPrincipale(annonceId);
    }

    // Récupérer l'image principale d'une annonce
    @Transactional(readOnly = true)
    public Optional<Image> obtenirImagePrincipale(Long annonceId) {
        return imageRepository.findImagePrincipaleByAnnonceId(annonceId);
    }

    // Définir une image comme principale
    public void definirImagePrincipale(Long imageId, String emailUtilisateur) {
        Image image = obtenirImageParId(imageId);

        // Vérifier que l'utilisateur peut modifier cette annonce
        if (!annonceService.peutModifierAnnonce(image.getAnnonce().getId(), emailUtilisateur)) {
            throw new BusinessException("Vous n'êtes pas autorisé à modifier cette image");
        }

        // Réinitialiser toutes les images de l'annonce
        imageRepository.resetImagesPrincipales(image.getAnnonce().getId());

        // Définir la nouvelle image principale
        imageRepository.setImagePrincipale(imageId, image.getAnnonce().getId());
    }

    // Modifier la description d'une image
    public Image modifierDescriptionImage(Long id, String nouvelleDescription, String emailUtilisateur) {
        Image image = obtenirImageParId(id);

        // Vérifier les autorisations
        if (!annonceService.peutModifierAnnonce(image.getAnnonce().getId(), emailUtilisateur)) {
            throw new BusinessException("Vous n'êtes pas autorisé à modifier cette image");
        }

        image.setDescription(nouvelleDescription);
        return imageRepository.save(image);
    }

    // Supprimer une image
    public void supprimerImage(Long id, String emailUtilisateur) {
        Image image = obtenirImageParId(id);

        // Vérifier les autorisations
        if (!annonceService.peutModifierAnnonce(image.getAnnonce().getId(), emailUtilisateur)) {
            throw new BusinessException("Vous n'êtes pas autorisé à supprimer cette image");
        }

        // Supprimer le fichier physique
        supprimerFichierPhysique(image.getCheminFichier());

        // Si c'était l'image principale, définir une autre image comme principale
        if (image.getEstPrincipale()) {
            List<Image> autresImages = imageRepository.findByAnnonceId(image.getAnnonce().getId());
            autresImages.removeIf(img -> img.getId().equals(id));

            if (!autresImages.isEmpty()) {
                Image nouvelleImagePrincipale = autresImages.get(0);
                nouvelleImagePrincipale.setEstPrincipale(true);
                imageRepository.save(nouvelleImagePrincipale);
            }
        }

        // Supprimer l'entité
        imageRepository.delete(image);
    }

    // Supprimer toutes les images d'une annonce
    public void supprimerToutesLesImagesAnnonce(Long annonceId) {
        List<Image> images = imageRepository.findByAnnonceId(annonceId);

        // Supprimer tous les fichiers physiques
        for (Image image : images) {
            supprimerFichierPhysique(image.getCheminFichier());
        }

        // Supprimer toutes les entités
        imageRepository.deleteByAnnonceId(annonceId);
    }

    // Récupérer les images par type de contenu
    @Transactional(readOnly = true)
    public List<Image> obtenirImagesParType(String typeContenu) {
        return imageRepository.findByTypeContenu(typeContenu);
    }

    // Récupérer les images récentes
    @Transactional(readOnly = true)
    public List<Image> obtenirImagesRecentes(int nombreJours) {
        LocalDateTime dateDebut = LocalDateTime.now().minusDays(nombreJours);
        return imageRepository.findImagesRecentes(dateDebut);
    }

    // Statistiques des images
    @Transactional(readOnly = true)
    public List<Object[]> obtenirStatistiquesParType() {
        return imageRepository.getStatistiquesParType();
    }

    // Calculer la taille totale des images d'une annonce
    @Transactional(readOnly = true)
    public Long calculerTailleTotaleAnnonce(Long annonceId) {
        return imageRepository.sumTailleByAnnonceId(annonceId);
    }

    // Nettoyer les images orphelines
    public void nettoyerImagesOrphelines() {
        List<Image> imagesOrphelines = imageRepository.findImagesOrphelines();

        for (Image image : imagesOrphelines) {
            supprimerFichierPhysique(image.getCheminFichier());
            imageRepository.delete(image);
        }
    }

    // Nettoyer les images anciennes
    public void nettoyerImagesAnciennes(int nombreJours) {
        LocalDateTime dateLimit = LocalDateTime.now().minusDays(nombreJours);
        List<Image> imagesAnciennes = imageRepository.findImagesAnciennes(dateLimit);

        for (Image image : imagesAnciennes) {
            supprimerFichierPhysique(image.getCheminFichier());
            imageRepository.delete(image);
        }
    }

    // Obtenir le contenu d'une image (pour affichage)
    @Transactional(readOnly = true)
    public byte[] obtenirContenuImage(Long id) {
        Image image = obtenirImageParId(id);

        try {
            Path cheminFichier = Paths.get(image.getCheminFichier());
            return Files.readAllBytes(cheminFichier);
        } catch (IOException e) {
            throw new BusinessException("Erreur lors de la lecture du fichier: " + e.getMessage());
        }
    }

    // Méthodes utilitaires privées
    private void validerFichier(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("Le fichier est vide");
        }

        if (file.getSize() > maxFileSize) {
            throw new BusinessException("Le fichier est trop volumineux (max: " + (maxFileSize / 1024 / 1024) + "MB)");
        }

        String typeContenu = file.getContentType();
        if (typeContenu == null || !TYPES_AUTORISES.contains(typeContenu.toLowerCase())) {
            throw new BusinessException("Type de fichier non autorisé. Types acceptés: " + String.join(", ", TYPES_AUTORISES));
        }

        String nomFichier = file.getOriginalFilename();
        if (nomFichier == null || !nomFichier.contains(".")) {
            throw new BusinessException("Nom de fichier invalide");
        }
    }

    private void supprimerFichierPhysique(String cheminFichier) {
        try {
            Path path = Paths.get(cheminFichier);
            if (Files.exists(path)) {
                Files.delete(path);
            }
        } catch (IOException e) {
            // Log l'erreur mais ne pas faire échouer l'opération
            System.err.println("Erreur lors de la suppression du fichier: " + e.getMessage());
        }
    }
}