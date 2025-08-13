package com.studhelp.StudToSELL.repository;


import com.studhelp.StudToSELL.entity.Annonce;
import com.studhelp.StudToSELL.entity.enums.TypeAnnonce;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AnnonceRepository extends JpaRepository<Annonce, Long> {

    // Annonces disponibles
    @Query("SELECT a FROM Annonce a WHERE a.disponible = true ORDER BY a.datePublication DESC")
    Page<Annonce> findAllDisponibles(Pageable pageable);

    // Annonces par auteur
    @Query("SELECT a FROM Annonce a WHERE a.auteur.id = :auteurId ORDER BY a.datePublication DESC")
    List<Annonce> findByAuteurId(@Param("auteurId") Long auteurId);

    @Query("SELECT a FROM Annonce a WHERE a.auteur.id = :auteurId ORDER BY a.datePublication DESC")
    Page<Annonce> findByAuteurId(@Param("auteurId") Long auteurId, Pageable pageable);

    // Annonces par type
    @Query("SELECT a FROM Annonce a WHERE a.type = :type AND a.disponible = true ORDER BY a.datePublication DESC")
    Page<Annonce> findByTypeAndDisponible(@Param("type") TypeAnnonce type, Pageable pageable);

    // Recherche par ville
    @Query("SELECT a FROM Annonce a WHERE LOWER(a.ville) LIKE LOWER(CONCAT('%', :ville, '%')) AND a.disponible = true")
    Page<Annonce> findByVilleContainingIgnoreCaseAndDisponible(@Param("ville") String ville, Pageable pageable);

    // Recherche par prix maximum
    @Query("SELECT a FROM Annonce a WHERE a.prix <= :prixMax AND a.disponible = true ORDER BY a.prix ASC")
    Page<Annonce> findByPrixLessThanEqualAndDisponible(@Param("prixMax") Double prixMax, Pageable pageable);

    // Recherche par gamme de prix
    @Query("SELECT a FROM Annonce a WHERE a.prix BETWEEN :prixMin AND :prixMax AND a.disponible = true ORDER BY a.prix ASC")
    Page<Annonce> findByPrixBetweenAndDisponible(
            @Param("prixMin") Double prixMin,
            @Param("prixMax") Double prixMax,
            Pageable pageable
    );

    // Recherche multicritères (requête principale)
    @Query("SELECT a FROM Annonce a WHERE " +
            "(:ville IS NULL OR LOWER(a.ville) LIKE LOWER(CONCAT('%', :ville, '%'))) AND " +
            "(:type IS NULL OR a.type = :type) AND " +
            "(:prixMax IS NULL OR a.prix <= :prixMax) AND " +
            "(:prixMin IS NULL OR a.prix >= :prixMin) AND " +
            "(:nombreChambres IS NULL OR a.nombreChambres >= :nombreChambres) AND " +
            "(:meuble IS NULL OR a.meuble = :meuble) AND " +
            "(:animauxAutorises IS NULL OR a.animauxAutorises = :animauxAutorises) AND " +
            "(:parkingDisponible IS NULL OR a.parkingDisponible = :parkingDisponible) AND " +
            "(:surfaceMin IS NULL OR a.surfaceM2 >= :surfaceMin) AND " +
            "a.disponible = true")
    Page<Annonce> findByFiltres(
            @Param("ville") String ville,
            @Param("type") TypeAnnonce type,
            @Param("prixMin") Double prixMin,
            @Param("prixMax") Double prixMax,
            @Param("nombreChambres") Integer nombreChambres,
            @Param("meuble") Boolean meuble,
            @Param("animauxAutorises") Boolean animauxAutorises,
            @Param("parkingDisponible") Boolean parkingDisponible,
            @Param("surfaceMin") Double surfaceMin,
            Pageable pageable
    );

    // Recherche textuelle (titre, description, ville)
    @Query("SELECT a FROM Annonce a WHERE " +
            "(LOWER(a.titre) LIKE LOWER(CONCAT('%', :motCle, '%')) OR " +
            "LOWER(a.description) LIKE LOWER(CONCAT('%', :motCle, '%')) OR " +
            "LOWER(a.ville) LIKE LOWER(CONCAT('%', :motCle, '%')) OR " +
            "LOWER(a.adresse) LIKE LOWER(CONCAT('%', :motCle, '%'))) AND " +
            "a.disponible = true")
    Page<Annonce> findByMotCle(@Param("motCle") String motCle, Pageable pageable);

    // Annonces récentes
    @Query("SELECT a FROM Annonce a WHERE a.datePublication >= :dateDebut AND a.disponible = true ORDER BY a.datePublication DESC")
    List<Annonce> findAnnoncesRecentes(@Param("dateDebut") LocalDateTime dateDebut);

    // Annonces les plus populaires (avec le plus d'offres)
    @Query("SELECT a FROM Annonce a WHERE a.disponible = true ORDER BY SIZE(a.offres) DESC")
    Page<Annonce> findAnnoncesPopulaires(Pageable pageable);

    // Annonces avec images (évite N+1 queries)
    @Query("SELECT DISTINCT a FROM Annonce a LEFT JOIN FETCH a.images WHERE a.id = :id")
    Optional<Annonce> findByIdWithImages(@Param("id") Long id);

    // Annonces avec auteur et images
    @Query("SELECT DISTINCT a FROM Annonce a LEFT JOIN FETCH a.images LEFT JOIN FETCH a.auteur WHERE a.id = :id")
    Optional<Annonce> findByIdWithImagesAndAuteur(@Param("id") Long id);

    // Annonces similaires (même ville et type, prix proche)
    @Query("SELECT a FROM Annonce a WHERE " +
            "a.ville = :ville AND " +
            "a.type = :type AND " +
            "a.prix BETWEEN :prixMin AND :prixMax AND " +
            "a.id != :annonceId AND " +
            "a.disponible = true " +
            "ORDER BY ABS(a.prix - :prixReference) ASC")
    List<Annonce> findAnnoncesSimilaires(
            @Param("ville") String ville,
            @Param("type") TypeAnnonce type,
            @Param("prixMin") Double prixMin,
            @Param("prixMax") Double prixMax,
            @Param("prixReference") Double prixReference,
            @Param("annonceId") Long annonceId,
            Pageable pageable
    );


    @Query("SELECT a.type, COUNT(a) FROM Annonce a WHERE a.disponible = true GROUP BY a.type")
    List<Object[]> countByType();


    @Query("SELECT a.ville, COUNT(a) FROM Annonce a WHERE a.disponible = true GROUP BY a.ville ORDER BY COUNT(a) DESC")
    List<Object[]> countByVille();


    @Query("SELECT a.type, AVG(a.prix) FROM Annonce a WHERE a.disponible = true GROUP BY a.type")
    List<Object[]> avgPrixByType();


    @Modifying
    @Query("UPDATE Annonce a SET a.disponible = false WHERE a.id = :id")
    void marquerIndisponible(@Param("id") Long id);

    // Supprimer les annonces anciennes
    @Modifying
    @Query("DELETE FROM Annonce a WHERE a.datePublication < :dateLimit AND a.disponible = false")
    void supprimerAnnoncesAnciennes(@Param("dateLimit") LocalDateTime dateLimit);
}
