package com.studhelp.StudToSELL.repository;

import com.studhelp.StudToSELL.entity.Utilisateur;
import com.studhelp.StudToSELL.entity.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    // Méthodes de recherche de base
    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Utilisateur> findByRole(Role role);

    // Recherche par nom (case insensitive)
    @Query("SELECT u FROM Utilisateur u WHERE LOWER(u.nom) LIKE LOWER(CONCAT('%', :nom, '%'))")
    List<Utilisateur> findByNomContainingIgnoreCase(@Param("nom") String nom);

    // Recherche avec pagination
    @Query("SELECT u FROM Utilisateur u WHERE LOWER(u.nom) LIKE LOWER(CONCAT('%', :nom, '%'))")
    Page<Utilisateur> findByNomContainingIgnoreCase(@Param("nom") String nom, Pageable pageable);

    // Recherche par rôle avec pagination
    Page<Utilisateur> findByRole(Role role, Pageable pageable);

    // Utilisateurs créés après une certaine date
    @Query("SELECT u FROM Utilisateur u WHERE u.dateCreation >= :dateDebut")
    List<Utilisateur> findUtilisateursRecents(@Param("dateDebut") LocalDateTime dateDebut);

    // Utilisateurs actifs (ayant publié au moins une annonce)
    @Query("SELECT DISTINCT u FROM Utilisateur u WHERE u.annonces IS NOT EMPTY")
    List<Utilisateur> findUtilisateursActifs();

    // Compter les utilisateurs par rôle
    @Query("SELECT COUNT(u) FROM Utilisateur u WHERE u.role = :role")
    Long countByRole(@Param("role") Role role);

    // Recherche multicritères
    @Query("SELECT u FROM Utilisateur u WHERE " +
            "(:nom IS NULL OR LOWER(u.nom) LIKE LOWER(CONCAT('%', :nom, '%'))) AND " +
            "(:email IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
            "(:role IS NULL OR u.role = :role)")
    Page<Utilisateur> findByMultipleFilters(
            @Param("nom") String nom,
            @Param("email") String email,
            @Param("role") Role role,
            Pageable pageable
    );

    // Utilisateurs avec leurs annonces (évite N+1 queries)
    @Query("SELECT DISTINCT u FROM Utilisateur u LEFT JOIN FETCH u.annonces WHERE u.id = :id")
    Optional<Utilisateur> findByIdWithAnnonces(@Param("id") Long id);

    // Utilisateurs gérants de cités avec au moins une annonce
    @Query("SELECT u FROM Utilisateur u WHERE u.role = 'CITE_OWNER' AND SIZE(u.annonces) > 0")
    List<Utilisateur> findGerantsActifs();
}