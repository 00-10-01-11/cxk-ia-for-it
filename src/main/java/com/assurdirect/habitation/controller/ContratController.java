package com.assurdirect.habitation.controller;

import com.assurdirect.habitation.model.Contrat;
import com.assurdirect.habitation.model.ContratRequest;
import com.assurdirect.habitation.model.ContratResponse;
import com.assurdirect.habitation.service.ContratService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur REST principal du micro-service Habitation.
 *
 * Endpoints disponibles :
 *   POST   /api/contrats                  → Créer un contrat (tunnel de souscription)
 *   GET    /api/contrats/{id}             → Récupérer un contrat
 *   GET    /api/contrats                  → Lister tous les contrats
 *   GET    /api/contrats/client/{id}      → Contrats d'un client
 *   PATCH  /api/contrats/{id}/statut      → Mettre à jour le statut
 *   GET    /api/contrats/diagnostic/doublons → Rapport doublons (Atelier 2)
 *   POST   /api/contrats/test/charge      → Simuler une charge (Atelier 3 - QA)
 */
@RestController
@RequestMapping("/api/contrats")
public class ContratController {

    private static final Logger log = LoggerFactory.getLogger(ContratController.class);

    @Autowired
    private ContratService contratService;

    // =========================================================
    // POST /api/contrats
    // Tunnel de souscription habitation
    // =========================================================
    @PostMapping
    public ResponseEntity<ContratResponse> creerContrat(@Valid @RequestBody ContratRequest request) {
        log.info("[API] POST /api/contrats | clientId={}", request.getClientId());
        Contrat contrat = contratService.createHabitationContract(request);
        ContratResponse response = new ContratResponse(contrat, "Contrat créé avec succès.");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // =========================================================
    // GET /api/contrats/{contractId}
    // =========================================================
    @GetMapping("/{contractId}")
    public ResponseEntity<Contrat> getContrat(@PathVariable String contractId) {
        log.info("[API] GET /api/contrats/{}", contractId);
        Contrat contrat = contratService.getContrat(contractId);
        if (contrat == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(contrat);
    }

    // =========================================================
    // GET /api/contrats
    // =========================================================
    @GetMapping
    public ResponseEntity<List<Contrat>> getAllContrats() {
        log.info("[API] GET /api/contrats (tous)");
        return ResponseEntity.ok(contratService.getAllContrats());
    }

    // =========================================================
    // GET /api/contrats/client/{clientId}
    // =========================================================
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Contrat>> getContratsByClient(@PathVariable String clientId) {
        log.info("[API] GET /api/contrats/client/{}", clientId);
        return ResponseEntity.ok(contratService.getContratsByClient(clientId));
    }

    // =========================================================
    // PATCH /api/contrats/{contractId}/statut
    // =========================================================
    @PatchMapping("/{contractId}/statut")
    public ResponseEntity<Contrat> updateStatut(
            @PathVariable String contractId,
            @RequestParam Contrat.StatutContrat statut) {
        log.info("[API] PATCH /api/contrats/{}/statut | nouveauStatut={}", contractId, statut);
        Contrat updated = contratService.updateStatut(contractId, statut);
        return ResponseEntity.ok(updated);
    }

    // =========================================================
    // GET /api/contrats/diagnostic/doublons
    // Rapport de détection des doublons — Atelier 2 (BA)
    // =========================================================
    @GetMapping("/diagnostic/doublons")
    public ResponseEntity<Map<String, Object>> diagnosticDoublons() {
        log.info("[API] GET /api/contrats/diagnostic/doublons");
        List<Object[]> doublons = contratService.detecterDoublons();

        Map<String, Object> rapport = new HashMap<>();
        rapport.put("nbGroupesDoublons", doublons.size());
        rapport.put("doublons", doublons.stream().map(row -> {
            Map<String, Object> g = new HashMap<>();
            g.put("clientId", row[0]);
            g.put("typeBien", row[1]);
            g.put("prime", row[2]);
            g.put("occurrences", row[3]);
            return g;
        }).toList());

        return ResponseEntity.ok(rapport);
    }

    // =========================================================
    // POST /api/contrats/test/charge
    // Simulation de charge concurrent pour déclencher le bug
    // Atelier 3 – Tests & QA / DevOps
    // =========================================================
    @PostMapping("/test/charge")
    public ResponseEntity<Map<String, Object>> simulerCharge(
            @RequestParam(defaultValue = "10") int nbRequetes,
            @RequestParam(defaultValue = "CLIENT-TEST-001") String clientId) throws InterruptedException {

        log.warn("[API] 🧪 TEST CHARGE | {} requêtes simultanées | clientId={}", nbRequetes, clientId);

        if (nbRequetes > 200) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erreur", "Maximum 200 requêtes pour ce test."));
        }

        ContratRequest template = new ContratRequest();
        template.setClientId(clientId);
        template.setTypeBien("APPARTEMENT");
        template.setPrimeAnnuelle(350.0);
        template.setValeurBien(150000.0);
        template.setSourceAppel("PORTAIL");

        int succes = 0;
        int erreurs = 0;

        // Lancement simultané des threads pour déclencher la race condition
        Thread[] threads = new Thread[nbRequetes];
        int[] resultats = new int[nbRequetes];

        for (int i = 0; i < nbRequetes; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> {
                try {
                    contratService.createHabitationContract(template);
                    resultats[idx] = 1; // succès
                } catch (Exception e) {
                    log.error("[TEST CHARGE] Thread {} → ERREUR : {}", idx, e.getMessage());
                    resultats[idx] = 0; // échec
                }
            });
        }

        // Démarrage simultané (meilleure approximation de la concurrence)
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        for (int r : resultats) {
            if (r == 1) succes++;
            else erreurs++;
        }

        List<Object[]> doublons = contratService.detecterDoublons();

        Map<String, Object> rapport = new HashMap<>();
        rapport.put("nbRequetes", nbRequetes);
        rapport.put("succes", succes);
        rapport.put("erreurs", erreurs);
        rapport.put("doublonsDetectes", doublons.size());
        rapport.put("message", erreurs > 0
                ? "⚠️ Race condition détectée ! " + erreurs + " doublon(s) produit(s)."
                : "✅ Aucune erreur — augmentez nbRequetes pour déclencher le bug.");

        return ResponseEntity.ok(rapport);
    }
}
