package com.assurdirect.habitation.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * Entité représentant un contrat d'assurance habitation.
 * Simule la table CONTRAT_HAB de l'AS400 (DB2).
 */
@Entity
@Table(name = "CONTRAT_HAB")
public class Contrat {

    @Id
    @Column(name = "CONTRACT_ID", nullable = false, unique = true, length = 30)
    private String contractId;

    @NotBlank
    @Column(name = "CLIENT_ID", nullable = false, length = 20)
    private String clientId;

    @NotBlank
    @Column(name = "TYPE_BIEN", nullable = false, length = 20)
    private String typeBien; // APPARTEMENT, MAISON, STUDIO

    @NotNull
    @DecimalMin("50.0")
    @DecimalMax("10000.0")
    @Column(name = "PRIME_ANNUELLE", nullable = false)
    private Double primeAnnuelle;

    @NotNull
    @DecimalMin("10000.0")
    @Column(name = "VALEUR_BIEN", nullable = false)
    private Double valeurBien;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUT", nullable = false, length = 20)
    private StatutContrat statut = StatutContrat.EN_COURS;

    @Column(name = "DATE_CREATION", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "DATE_MAJ")
    private LocalDateTime dateMiseAJour;

    @Column(name = "SOURCE_APPEL", length = 20)
    private String sourceAppel; // PORTAIL, COURTIER, CONSEILLER

    public enum StatutContrat {
        EN_COURS, VALIDE, REFUSE, ANNULE
    }

    // --- Getters & Setters ---

    public String getContractId() { return contractId; }
    public void setContractId(String contractId) { this.contractId = contractId; }

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getTypeBien() { return typeBien; }
    public void setTypeBien(String typeBien) { this.typeBien = typeBien; }

    public Double getPrimeAnnuelle() { return primeAnnuelle; }
    public void setPrimeAnnuelle(Double primeAnnuelle) { this.primeAnnuelle = primeAnnuelle; }

    public Double getValeurBien() { return valeurBien; }
    public void setValeurBien(Double valeurBien) { this.valeurBien = valeurBien; }

    public StatutContrat getStatut() { return statut; }
    public void setStatut(StatutContrat statut) { this.statut = statut; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateMiseAJour() { return dateMiseAJour; }
    public void setDateMiseAJour(LocalDateTime dateMiseAJour) { this.dateMiseAJour = dateMiseAJour; }

    public String getSourceAppel() { return sourceAppel; }
    public void setSourceAppel(String sourceAppel) { this.sourceAppel = sourceAppel; }

    @Override
    public String toString() {
        return "Contrat{contractId='" + contractId + "', clientId='" + clientId +
               "', typeBien='" + typeBien + "', prime=" + primeAnnuelle +
               ", statut=" + statut + "}";
    }
}
