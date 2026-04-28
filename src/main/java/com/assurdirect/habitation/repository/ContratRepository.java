package com.assurdirect.habitation.repository;

import com.assurdirect.habitation.model.Contrat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository JPA simulant l'accès à la table CONTRAT_HAB de l'AS400.
 */
@Repository
public interface ContratRepository extends JpaRepository<Contrat, String> {

    List<Contrat> findByClientId(String clientId);

    List<Contrat> findByStatut(Contrat.StatutContrat statut);

    List<Contrat> findByTypeBien(String typeBien);

    /**
     * Requête de détection des doublons :
     * même clientId + même typeBien + même prime créés dans un intervalle rapproché.
     * Utilisée pour l'Atelier 2 (Business Analyst / Développeur).
     */
    @Query("""
            SELECT c FROM Contrat c
            WHERE c.clientId = :clientId
              AND c.typeBien = :typeBien
              AND c.primeAnnuelle = :prime
              AND c.dateCreation >= :depuis
            ORDER BY c.dateCreation ASC
            """)
    List<Contrat> findDoublonsPotentiels(
            @Param("clientId") String clientId,
            @Param("typeBien") String typeBien,
            @Param("prime") Double prime,
            @Param("depuis") LocalDateTime depuis);

    /**
     * Compte tous les contrats créés en doublon (même clientId, même typeBien, même prime).
     * Utilisée pour le rapport de l'Atelier 2 BA.
     */
    @Query("""
            SELECT c.clientId, c.typeBien, c.primeAnnuelle, COUNT(c) as nb
            FROM Contrat c
            GROUP BY c.clientId, c.typeBien, c.primeAnnuelle
            HAVING COUNT(c) > 1
            ORDER BY nb DESC
            """)
    List<Object[]> findGroupesDoublons();
}
