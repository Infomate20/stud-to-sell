package com.studhelp.StudToSELL.repository;


import com.studhelp.StudToSELL.entity.Image;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ImageRepository extends JpaRepository<Image, Long> {

    // Images par annonce
    List<Image> findByAnnonceId(Long annonceId);

    @Query("SELECT i FROM Image i WHERE i.annonce.id = :annonceId ORDER BY i.estPrincipale DESC, i.dateUpload ASC")
    List<Image> findByAnnonceIdOrderByPrincipale(@Param("annonceId") Long annonceId);

    // Image principale d'une annonce
    @Query("SELECT i FROM Image i WHERE i.annonce.id = :annonceId AND i.estPrincipale = true")
    Optional<Image> findImagePrincipaleByAnnonceId(@Param("annonceId") Long annonceId);

    // Images par type de contenu
    List<Image> findByTypeContenu(String typeContenu);

    // Images par nom de fichier
    Optional<Image> findByNomFichier(String nomFichier);

    // Images par chemin de fichier
    Optional<Image> findByCheminFichier(String cheminFichier);

    // Images uploadées après une certaine date
    @Query("SELECT i FROM Image i WHERE i.dateUpload >= :dateDebut")
    List<Image> findImagesRecentes(@Param("dateDebut") LocalDateTime dateDebut);

    // Images avec pagination
    @Query("SELECT i FROM Image i WHERE i.annonce.id = :annonceId")
    Page<Image> findByAnnonceId(@Param("annonceId") Long annonceId, Pageable pageable);

    // Images par taille (grandes images)
    @Query("SELECT i FROM Image i WHERE i.taille > :tailleMin")
    List<Image> findByTailleGreaterThan(@Param("tailleMin") Long tailleMin);

    // Images par auteur d'annonce
    @Query("SELECT i FROM Image i WHERE i.annonce.auteur.id = :auteurId")
    List<Image> findByAuteurId(@Param("auteurId") Long auteurId);

    // Compter les images par annonce
    @Query("SELECT COUNT(i) FROM Image i WHERE i.annonce.id = :annonceId")
    Long countByAnnonceId(@Param("annonceId") Long annonceId);

    // Taille totale des images par annonce
    @Query("SELECT COALESCE(SUM(i.taille), 0) FROM Image i WHERE i.annonce.id = :annonceId")
    Long sumTailleByAnnonceId(@Param("annonceId") Long annonceId);

    // Vérifier s'il existe déjà une image principale pour une annonce
    @Query("SELECT COUNT(i) > 0 FROM Image i WHERE i.annonce.id = :annonceId AND i.estPrincipale = true")
    boolean existsImagePrincipaleForAnnonce(@Param("annonceId") Long annonceId);

    // Images orphelines (sans annonce associée - ne devrait pas arriver avec les contraintes)
    @Query("SELECT i FROM Image i WHERE i.annonce IS NULL")
    List<Image> findImagesOrphelines();

    // Supprimer toutes les images d'une annonce
    @Modifying
    @Query("DELETE FROM Image i WHERE i.annonce.id = :annonceId")
    void deleteByAnnonceId(@Param("annonceId") Long annonceId);


    // Supprimer les images par chemin de fichier
    @Modifying
    @Query("DELETE FROM Image i WHERE i.cheminFichier = :cheminFichier")
    void deleteByCheminFichier(@Param("cheminFichier") String cheminFichier);

    // Réinitialiser toutes les images principales d'une annonce
    @Modifying
    @Query("UPDATE Image i SET i.estPrincipale = false WHERE i.annonce.id = :annonceId")
    void resetImagesPrincipales(@Param("annonceId") Long annonceId);

    // Définir une image comme principale
    @Modifying
    @Query("UPDATE Image i SET i.estPrincipale = CASE WHEN i.id = :imageId THEN true ELSE false END WHERE i.annonce.id = :annonceId")
    void setImagePrincipale(@Param("imageId") Long imageId, @Param("annonceId") Long annonceId);

    // Statistiques des images
    @Query("SELECT i.typeContenu, COUNT(i), AVG(i.taille) FROM Image i GROUP BY i.typeContenu")
    List<Object[]> getStatistiquesParType();

    // Images anciennes à nettoyer
    @Query("SELECT i FROM Image i WHERE i.dateUpload < :dateLimit")
    List<Image> findImagesAnciennes(@Param("dateLimit") LocalDateTime dateLimit);
}
