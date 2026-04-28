package com.assurdirect.habitation.service;

import com.assurdirect.habitation.model.Contrat;
import com.assurdirect.habitation.model.ContratRequest;
import com.assurdirect.habitation.repository.AS400Repository;
import com.assurdirect.habitation.repository.ContratRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service métier pour la gestion des contrats habitation.
 *
 * ============================================================
 * ⚠️  BUG INTENTIONNEL POUR LE SERIOUS GAME – RACE CONDITION
 * ============================================================
 *
 * Ligne 55 :  String contractId = "HAB-" + System.currentTimeMillis();
 *
 * PROBLÈME :
 *   System.currentTimeMillis() retourne le temps en millisecondes.
 *   Sous forte charge (100+ requêtes simultanées depuis le portail),
 *   plusieurs threads peuvent obtenir la MÊME valeur milliseconde
 *   et donc générer le MÊME contractId → DOUBLON en base AS400.
 *
 * SYMPTÔMES OBSERVÉS :
 *   - Erreurs "DataIntegrityViolationException" dans les logs
 *   - Contrats clients en état ANNULE sans explication
 *   - Métriques AS400 : pics d'erreurs à heure pleine
 *
 * CORRECTION (Atelier 3 - Développeur) :
 *   Remplacer par : UUID.randomUUID().toString()
 *   Ou utiliser une séquence DB2 côté AS400.
 *
 * ============================================================
 */
@Service
public class ContratService {

    private static final Logger log = LoggerFactory.getLogger(ContratService.class);

    @Autowired
    private AS400Repository as400Repository;

    @Autowired
    private ContratRepository contratRepository;

    /**
     * Crée un nouveau contrat habitation et le persiste dans l'AS400.
     *
     * ⚠️  RACE CONDITION : contractId généré sans synchronisation.
     */
    public Contrat createHabitationContract(ContratRequest request) {
        log.info("[SERVICE] Création contrat | clientId={} | typeBien={} | source={}",
                request.getClientId(), request.getTypeBien(), request.getSourceAppel());

        // =====================================================
        // BUG ICI ↓  —  System.currentTimeMillis() non unique
        // sous concurrence élevée (ex: 100 appels simultanés)
        // =====================================================
        String contractId = "HAB-" + System.currentTimeMillis();

        Contrat contrat = new Contrat();
        contrat.setContractId(contractId);
        contrat.setClientId(request.getClientId());
        contrat.setTypeBien(request.getTypeBien());
        contrat.setPrimeAnnuelle(request.getPrimeAnnuelle());
        contrat.setValeurBien(request.getValeurBien());
        contrat.setSourceAppel(request.getSourceAppel());
        contrat.setStatut(Contrat.StatutContrat.EN_COURS);

        // Appel AS400 (bloquant, latence simulée ~300ms)
        Contrat saved = as400Repository.saveToAS400(contrat);

        log.info("[SERVICE] Contrat créé | contractId={}", saved.getContractId());
        return saved;
    }

    /**
     * Récupère un contrat par son identifiant.
     */
    public Contrat getContrat(String contractId) {
        log.info("[SERVICE] Récupération contrat | contractId={}", contractId);
        return as400Repository.findById(contractId);
    }

    /**
     * Liste tous les contrats d'un client.
     */
    public List<Contrat> getContratsByClient(String clientId) {
        log.info("[SERVICE] Recherche contrats | clientId={}", clientId);
        return contratRepository.findByClientId(clientId);
    }

    /**
     * Retourne tous les groupes de doublons détectés en base.
     * Utilisé par l'endpoint de diagnostic (Atelier 2 - Business Analyst).
     */
    public List<Object[]> detecterDoublons() {
        log.info("[SERVICE] Analyse des doublons en base...");
        List<Object[]> doublons = contratRepository.findGroupesDoublons();
        if (doublons.isEmpty()) {
            log.info("[SERVICE] Aucun doublon détecté.");
        } else {
            log.warn("[SERVICE] ⚠️  {} groupe(s) de doublons trouvés !", doublons.size());
        }
        return doublons;
    }

    /**
     * Met à jour le statut d'un contrat.
     */
    public Contrat updateStatut(String contractId, Contrat.StatutContrat nouveauStatut) {
        log.info("[SERVICE] Mise à jour statut | contractId={} | nouveauStatut={}", contractId, nouveauStatut);
        Contrat contrat = contratRepository.findById(contractId)
                .orElseThrow(() -> new IllegalArgumentException("Contrat introuvable : " + contractId));
        contrat.setStatut(nouveauStatut);
        contrat.setDateMiseAJour(LocalDateTime.now());
        return contratRepository.save(contrat);
    }

    /**
     * Retourne tous les contrats (pour le tableau de bord admin).
     */
    public List<Contrat> getAllContrats() {
        return contratRepository.findAll();
    }
}
