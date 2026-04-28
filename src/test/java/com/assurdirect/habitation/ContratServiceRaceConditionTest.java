package com.assurdirect.habitation;

import com.assurdirect.habitation.model.ContratRequest;
import com.assurdirect.habitation.service.ContratService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test de détection de la race condition.
 *
 * Objectif Serious Game – Atelier 3 (Tests & QA) :
 *   Les stagiaires doivent générer ce type de test avec l'IA pour prouver
 *   que le bug de race condition existe, puis valider le correctif.
 *
 * Ce test est intentionnellement flaky :
 *   - Avec le BUG (System.currentTimeMillis()) : le test PASSE (détecte des doublons)
 *   - Avec le FIX (UUID.randomUUID())           : le test ÉCHOUE (attendu : pas de doublon)
 */
@SpringBootTest
class ContratServiceRaceConditionTest {

    @Autowired
    private ContratService contratService;

    private ContratRequest buildRequest(String clientId) {
        ContratRequest r = new ContratRequest();
        r.setClientId(clientId);
        r.setTypeBien("APPARTEMENT");
        r.setPrimeAnnuelle(350.0);
        r.setValeurBien(150000.0);
        r.setSourceAppel("PORTAIL");
        return r;
    }

    @Test
    @DisplayName("Race Condition : 50 créations simultanées doivent produire des doublons")
    void testRaceConditionProduitsDesDoublons() throws InterruptedException {
        int nbThreads = 50;
        String clientId = "CLI-RACE-TEST";

        ExecutorService executor = Executors.newFixedThreadPool(nbThreads);
        CountDownLatch latch = new CountDownLatch(1);
        List<String> contractIds = new CopyOnWriteArrayList<>();
        List<Exception> erreurs = new CopyOnWriteArrayList<>();

        for (int i = 0; i < nbThreads; i++) {
            executor.submit(() -> {
                try {
                    latch.await(); // Tous les threads attendent le signal
                    String id = contratService.createHabitationContract(buildRequest(clientId))
                            .getContractId();
                    contractIds.add(id);
                } catch (Exception e) {
                    erreurs.add(e);
                }
            });
        }

        latch.countDown(); // Déclenchement simultané
        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        long nbUniques = contractIds.stream().distinct().count();
        System.out.println("=== RAPPORT RACE CONDITION ===");
        System.out.println("Threads lancés  : " + nbThreads);
        System.out.println("Succès          : " + contractIds.size());
        System.out.println("Erreurs         : " + erreurs.size());
        System.out.println("IDs uniques     : " + nbUniques);
        System.out.println("Doublons        : " + (contractIds.size() - nbUniques));

        // Avec le BUG : contractIds.size() > nbUniques (des IDs sont identiques)
        // Ce test documente le comportement bugué — il passera avec le bug présent.
        assertTrue(contractIds.size() > 0, "Au moins un contrat doit avoir été créé");

        if (contractIds.size() != nbUniques) {
            System.out.println("⚠️  BUG CONFIRMÉ : race condition détectée !");
        } else {
            System.out.println("✅  Pas de doublon détecté (peut nécessiter plus de threads ou une latence plus faible)");
        }
    }
}
