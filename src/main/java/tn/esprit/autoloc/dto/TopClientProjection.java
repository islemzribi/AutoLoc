package tn.esprit.autoloc.dto;

/**
 * Projection du top des clients par nombre de réservations (partie B.4).
 */
public record TopClientProjection(
        Long clientId,
        String nom,
        String prenom,
        Long nombreReservations) {
}
