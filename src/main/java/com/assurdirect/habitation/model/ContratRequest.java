package com.assurdirect.habitation.model;

import jakarta.validation.constraints.*;

/**
 * DTO de la requête de création d'un contrat habitation.
 */
public class ContratRequest {

    @NotBlank(message = "Le clientId est obligatoire")
    private String clientId;

    @NotBlank(message = "Le type de bien est obligatoire")
    @Pattern(regexp = "APPARTEMENT|MAISON|STUDIO", message = "typeBien doit être APPARTEMENT, MAISON ou STUDIO")
    private String typeBien;

    @NotNull(message = "La prime annuelle est obligatoire")
    @DecimalMin(value = "50.0", message = "La prime minimale est 50€")
    @DecimalMax(value = "10000.0", message = "La prime maximale est 10000€")
    private Double primeAnnuelle;

    @NotNull(message = "La valeur du bien est obligatoire")
    @DecimalMin(value = "10000.0", message = "La valeur minimale du bien est 10000€")
    private Double valeurBien;

    @NotBlank(message = "La source d'appel est obligatoire")
    @Pattern(regexp = "PORTAIL|COURTIER|CONSEILLER", message = "sourceAppel doit être PORTAIL, COURTIER ou CONSEILLER")
    private String sourceAppel;

    // --- Getters & Setters ---

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getTypeBien() { return typeBien; }
    public void setTypeBien(String typeBien) { this.typeBien = typeBien; }

    public Double getPrimeAnnuelle() { return primeAnnuelle; }
    public void setPrimeAnnuelle(Double primeAnnuelle) { this.primeAnnuelle = primeAnnuelle; }

    public Double getValeurBien() { return valeurBien; }
    public void setValeurBien(Double valeurBien) { this.valeurBien = valeurBien; }

    public String getSourceAppel() { return sourceAppel; }
    public void setSourceAppel(String sourceAppel) { this.sourceAppel = sourceAppel; }
}
