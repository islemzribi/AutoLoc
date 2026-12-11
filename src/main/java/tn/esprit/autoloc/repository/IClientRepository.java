package tn.esprit.autoloc.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.TopClientProjection;

public interface IClientRepository extends JpaRepository<Client, Long> {

    /**
     * Recherche les clients correspondant exactement au nom et au prénom fournis.
     */
    List<Client> findByNomAndPrenom(String nom, String prenom);

    /**
     * Requête JPQL (partie B.4) : top 5 des clients par nombre de réservations.
     * Le JOIN exclut les clients sans réservation ; le Pageable limite à 5 lignes.
     */
    @Query("""
            SELECT new tn.esprit.autoloc.dto.TopClientProjection(
                        c.idClient, c.nom, c.prenom, COUNT(r))
            FROM Client c
            JOIN c.reservations r
            GROUP BY c.idClient, c.nom, c.prenom
            ORDER BY COUNT(r) DESC
            """)
    List<TopClientProjection> findTopClientsParReservations(Pageable pageable);
}
