package com.assurdirect.habitation.model;

import java.time.LocalDateTime;

/**
 * DTO de réponse retourné par l'API après création d'un contrat.
 */
public class ContratResponse {

    private String contractId;
    private String clientId;
    private String typeBien;
    private Double primeAnnuelle;
    private String statut;
    private LocalDateTime dateCreation;
    private String message;

    // Constructeur succès
    public ContratResponse(Contrat contrat, String message) {
        this.contractId = contrat.getContractId();
        this.clientId = contrat.getClientId();
        this.typeBien = contrat.getTypeBien();
        this.primeAnnuelle = contrat.getPrimeAnnuelle();
        this.statut = contrat.getStatut().name();
        this.dateCreation = contrat.getDateCreation();
        this.message = message;
    }

    // Getters
    public String getContractId() { return contractId; }
    public String getClientId() { return clientId; }
    public String getTypeBien() { return typeBien; }
    public Double getPrimeAnnuelle() { return primeAnnuelle; }
    public String getStatut() { return statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public String getMessage() { return message; }
}
