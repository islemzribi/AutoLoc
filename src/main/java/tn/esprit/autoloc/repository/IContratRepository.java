package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.autoloc.domain.Contrat;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    /**
     * Récupère les contrats dont la date de fin de la réservation associée
     * est comprise entre les deux dates fournies (bornes incluses).
     * Utilisé pour les contrats arrivant à échéance.
     */
    List<Contrat> findByReservationDateFinBetween(LocalDate debut, LocalDate fin);

    /**
     * Requête dérivée (partie A.1) : contrats d'un client identifié par son nom
     * et son prénom. Le client n'est pas porté directement par le contrat,
     * d'où le chemin imbriqué Reservation -> Client.
     */
    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);
}
