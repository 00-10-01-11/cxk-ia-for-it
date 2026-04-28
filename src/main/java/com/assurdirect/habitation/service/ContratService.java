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
     */
    public Contrat createHabitationContract(ContratRequest request) {
        log.info("[SERVICE] Création contrat | clientId={} | typeBien={} | source={}",
                request.getClientId(), request.getTypeBien(), request.getSourceAppel());

        String contractId = "HAB-" + System.currentTimeMillis();

        Contrat contrat = new Contrat();
        contrat.setContractId(contractId);
        contrat.setClientId(request.getClientId());
        contrat.setTypeBien(request.getTypeBien());
        contrat.setPrimeAnnuelle(request.getPrimeAnnuelle());
        contrat.setValeurBien(request.getValeurBien());
        contrat.setSourceAppel(request.getSourceAppel());
        contrat.setStatut(Contrat.StatutContrat.EN_COURS);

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
     * Retourne les groupes de contrats identiques détectés en base.
     */
    public List<Object[]> detecterDoublons() {
        log.info("[SERVICE] Analyse des contrats en base...");
        return contratRepository.findGroupesDoublons();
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
     * Retourne tous les contrats.
     */
    public List<Contrat> getAllContrats() {
        return contratRepository.findAll();
    }
}
