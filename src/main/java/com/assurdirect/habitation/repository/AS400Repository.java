package com.assurdirect.habitation.repository;

import com.assurdirect.habitation.model.Contrat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

/**
 * Couche d'abstraction simulant l'écriture vers l'AS400 (DB2/400).
 *
 * En production, cet adaptateur ferait appel au driver JT400 (IBM Toolbox for Java)
 * via JDBC : jdbc:as400://192.168.1.10/HABITATION
 *
 * Pour le Serious Game, on délègue à H2 en mémoire tout en simulant
 * la latence réseau AS400 (configurable dans application.properties).
 */
@Repository
public class AS400Repository {

    private static final Logger log = LoggerFactory.getLogger(AS400Repository.class);

    @Autowired
    private ContratRepository contratRepository;

    /**
     * Latence simulée de l'AS400 en millisecondes.
     * Valeur par défaut : 300 ms (représentative d'un AS400 sous charge).
     */
    @Value("${as400.simulated-latency-ms:300}")
    private int simulatedLatencyMs;

    /**
     * Sauvegarde un contrat dans l'AS400 (simulé).
     */
    public Contrat saveToAS400(Contrat contrat) {
        long debut = System.currentTimeMillis();
        log.info("[AS400] → WRITE BEGIN | contractId={} | clientId={} | typeBien={}",
                contrat.getContractId(), contrat.getClientId(), contrat.getTypeBien());

        simulerLatenceAS400();

        contrat.setDateCreation(LocalDateTime.now());
        Contrat saved = contratRepository.save(contrat);

        long duree = System.currentTimeMillis() - debut;
        log.info("[AS400] ← WRITE END   | contractId={} | durée={}ms | statut={}",
                saved.getContractId(), duree, saved.getStatut());

        if (duree > 2000) {
            log.error("[AS400] 🔴 SLOW QUERY ALERT | contractId={} | durée={}ms > seuil 2000ms",
                    saved.getContractId(), duree);
        }

        return saved;
    }

    /**
     * Lecture d'un contrat depuis l'AS400 (simulé).
     */
    public Contrat findById(String contractId) {
        long debut = System.currentTimeMillis();
        log.info("[AS400] → READ BEGIN | contractId={}", contractId);

        simulerLatenceAS400();

        Contrat contrat = contratRepository.findById(contractId).orElse(null);
        long duree = System.currentTimeMillis() - debut;

        if (contrat == null) {
            log.warn("[AS400] ← READ MISS  | contractId={} introuvable | durée={}ms", contractId, duree);
        } else {
            log.info("[AS400] ← READ HIT   | contractId={} | durée={}ms", contractId, duree);
        }
        return contrat;
    }

    private void simulerLatenceAS400() {
        try {
            Thread.sleep(simulatedLatencyMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[AS400] Appel interrompu pendant la simulation de latence");
        }
    }
}
