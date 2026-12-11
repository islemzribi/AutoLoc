package tn.esprit.autoloc.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.dto.ChiffreAffairesProjection;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    /**
     * Requête dérivée (partie A.3) : agences possédant au moins un contrat dont
     * le montant total dépasse le seuil fourni. Distinct évite les doublons
     * lorsqu'une agence cumule plusieurs contrats au-dessus du seuil.
     * Chemin : Agence -> Vehicule -> Reservation -> Contrat.
     */
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);

    /**
     * Requête JPQL (partie B.2) : chiffre d'affaires par agence.
     * Le regroupement se fait sur l'identifiant et le nom de l'agence.
     */
    @Query("""
            SELECT new tn.esprit.autoloc.dto.ChiffreAffairesProjection(
                        a.idAgence, a.nom, SUM(c.montantTotal))
            FROM Agence a
            JOIN a.vehicules v
            JOIN v.reservations r
            JOIN r.contrat c
            GROUP BY a.idAgence, a.nom
            """)
    List<ChiffreAffairesProjection> calculerChiffreAffairesParAgence();
}
