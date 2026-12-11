package tn.esprit.autoloc.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Contrat proche de l'échéance, avec les informations utiles du client
 * et de la réservation (partie B.3).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContratEcheanceDTO {

    private Long idContrat;
    private LocalDate dateSignature;
    private BigDecimal montantTotal;
    private boolean valide;
    private Long idReservation;
    private LocalDate dateFinReservation;
    private Long idClient;
    private String clientNom;
    private String clientPrenom;
}
