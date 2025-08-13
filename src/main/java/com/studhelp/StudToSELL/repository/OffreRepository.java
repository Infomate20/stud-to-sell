package com.studhelp.StudToSELL.repository;


import com.studhelp.StudToSELL.entity.Offre;
import com.studhelp.StudToSELL.entity.enums.StatutOffre;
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
public interface OffreRepository extends JpaRepository<Offre, Long> {

    // Offres par annonce
    @Query("SELECT o FROM Offre o WHERE o.annonce.id = :annonceId ORDER BY o.dateCreation DESC")
    List<Offre> findByAnnonceId(@Param("annonceId") Long annonceId);

    @Query("SELECT o FROM Offre o WHERE o.annonce.id = :annonceId ORDER BY o.dateCreation DESC")
    Page<Offre> findByAnnonceId(@Param("annonceId") Long annonceId, Pageable pageable);

    // Offres par proposeur
    @Query("SELECT o FROM Offre o WHERE o.proposeur.id = :proposeurId ORDER BY o.dateCreation DESC")
    List<Offre> findByProposeurId(@Param("proposeurId") Long proposeurId);

    @Query("SELECT o FROM Offre o WHERE o.proposeur.id = :proposeurId ORDER BY o.dateCreation DESC")
    Page<Offre> findByProposeurId(@Param("proposeurId") Long proposeurId, Pageable pageable);

    // Offres reçues par un auteur d'annonces
    @Query("SELECT o FROM Offre o WHERE o.annonce.auteur.id = :auteurId ORDER BY o.dateCreation DESC")
    List<Offre> findOffresRecuesParAuteur(@Param("auteurId") Long auteurId);

    @Query("SELECT o FROM Offre o WHERE o.annonce.auteur.id = :auteurId ORDER BY o.dateCreation DESC")
    Page<Offre> findOffresRecuesParAuteur(@Param("auteurId") Long auteurId, Pageable pageable);

    // Offres par statut
    List<Offre> findByStatut(StatutOffre statut);

    @Query("SELECT o FROM Offre o WHERE o.statut = :statut ORDER BY o.dateCreation DESC")
    Page<Offre> findByStatut(@Param("statut") StatutOffre statut, Pageable pageable);

    // Offres en attente pour un auteur
    @Query("SELECT o FROM Offre o WHERE o.annonce.auteur.id = :auteurId AND o.statut = 'EN_ATTENTE' ORDER BY o.dateCreation DESC")
    List<Offre> findOffresEnAttenteParAuteur(@Param("auteurId") Long auteurId);

    // Offres par annonce et proposeur
    @Query("SELECT o FROM Offre o WHERE o.annonce.id = :annonceId AND o.proposeur.id = :proposeurId ORDER BY o.dateCreation DESC")
    List<Offre> findByAnnonceIdAndProposeurId(
            @Param("annonceId") Long annonceId,
            @Param("proposeurId") Long proposeurId
    );

    // Vérifier si un utilisateur a déjà fait une offre sur une annonce
    @Query("SELECT COUNT(o) > 0 FROM Offre o WHERE o.annonce.id = :annonceId AND o.proposeur.id = :proposeurId")
    boolean existsByAnnonceIdAndProposeurId(
            @Param("annonceId") Long annonceId,
            @Param("proposeurId") Long proposeurId
    );

    // Contre-offres
    @Query("SELECT o FROM Offre o WHERE o.offreParent.id = :offreParentId ORDER BY o.dateCreation ASC")
    List<Offre> findContreOffres(@Param("offreParentId") Long offreParentId);

    // Offres principales (non contre-offres)
    @Query("SELECT o FROM Offre o WHERE o.offreParent IS NULL")
    List<Offre> findOffresPrincipales();

    // Offres récentes
    @Query("SELECT o FROM Offre o WHERE o.dateCreation >= :dateDebut ORDER BY o.dateCreation DESC")
    List<Offre> findOffresRecentes(@Param("dateDebut") LocalDateTime dateDebut);

    // Meilleure offre pour une annonce
    @Query("SELECT o FROM Offre o WHERE o.annonce.id = :annonceId AND o.statut != 'REFUSEE' ORDER BY o.montant DESC")
    Optional<Offre> findMeilleureOffreParAnnonce(@Param("annonceId") Long annonceId);

    // Offres par gamme de montant
    @Query("SELECT o FROM Offre o WHERE o.montant BETWEEN :montantMin AND :montantMax ORDER BY o.montant DESC")
    List<Offre> findByMontantBetween(
            @Param("montantMin") Double montantMin,
            @Param("montantMax") Double montantMax
    );

    // Recherche multicritères
    @Query("SELECT o FROM Offre o WHERE " +
            "(:annonceId IS NULL OR o.annonce.id = :annonceId) AND " +
            "(:proposeurId IS NULL OR o.proposeur.id = :proposeurId) AND " +
            "(:statut IS NULL OR o.statut = :statut) AND " +
            "(:montantMin IS NULL OR o.montant >= :montantMin) AND " +
            "(:montantMax IS NULL OR o.montant <= :montantMax) AND " +
            "(:estContreOffre IS NULL OR o.estContreOffre = :estContreOffre) " +
            "ORDER BY o.dateCreation DESC")
    Page<Offre> findByFiltres(
            @Param("annonceId") Long annonceId,
            @Param("proposeurId") Long proposeurId,
            @Param("statut") StatutOffre statut,
            @Param("montantMin") Double montantMin,
            @Param("montantMax") Double montantMax,
            @Param("estContreOffre") Boolean estContreOffre,
            Pageable pageable
    );

    // Compter les offres par annonce
    @Query("SELECT COUNT(o) FROM Offre o WHERE o.annonce.id = :annonceId")
    Long countByAnnonceId(@Param("annonceId") Long annonceId);

    // Compter les offres par statut pour un auteur
    @Query("SELECT o.statut, COUNT(o) FROM Offre o WHERE o.annonce.auteur.id = :auteurId GROUP BY o.statut")
    List<Object[]> countByStatutParAuteur(@Param("auteurId") Long auteurId);

    // Montant moyen des offres par annonce
    @Query("SELECT AVG(o.montant) FROM Offre o WHERE o.annonce.id = :annonceId")
    Optional<Double> avgMontantByAnnonceId(@Param("annonceId") Long annonceId);

    // Statistiques des offres par utilisateur
    @Query("SELECT o.proposeur.nom, COUNT(o), AVG(o.montant) FROM Offre o GROUP BY o.proposeur.id, o.proposeur.nom ORDER BY COUNT(o) DESC")
    List<Object[]> getStatistiquesParProposeur();

    // Offres avec détails complets (évite N+1 queries)
    @Query("SELECT DISTINCT o FROM Offre o LEFT JOIN FETCH o.annonce LEFT JOIN FETCH o.proposeur WHERE o.id = :id")
    Optional<Offre> findByIdWithDetails(@Param("id") Long id);

    // Offres non répondues depuis X jours
    @Query("SELECT o FROM Offre o WHERE o.statut = 'EN_ATTENTE' AND o.dateCreation < :dateLimit")
    List<Offre> findOffresNonRepondues(@Param("dateLimit") LocalDateTime dateLimit);

    // Marquer les offres comme refusées pour une annonce vendue/louée
    @Modifying
    @Query("UPDATE Offre o SET o.statut = 'REFUSEE' WHERE o.annonce.id = :annonceId AND o.statut = 'EN_ATTENTE'")
    void refuserToutesLesOffresEnAttente(@Param("annonceId") Long annonceId);

    // Supprimer les offres anciennes refusées
    @Modifying
    @Query("DELETE FROM Offre o WHERE o.statut = 'REFUSEE' AND o.dateCreation < :dateLimit")
    void supprimerOffresAnciennesRefusees(@Param("dateLimit") LocalDateTime dateLimit);

    // Dernière offre d'un proposeur sur une annonce
    @Query("SELECT o FROM Offre o WHERE o.annonce.id = :annonceId AND o.proposeur.id = :proposeurId ORDER BY o.dateCreation DESC")
    Optional<Offre> findDerniereOffreParAnnonceEtProposeur(
            @Param("annonceId") Long annonceId,
            @Param("proposeurId") Long proposeurId
    );
}