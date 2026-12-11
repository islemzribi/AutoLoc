package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    /**
     * Recherche un véhicule par son immatriculation (unique).
     */
    Optional<Vehicule> findByImmatriculation(String immatriculation);

    /**
     * Requête JPQL (partie B.1) : véhicules d'une ville et d'une catégorie
     * n'ayant aucune réservation chevauchante sur la période demandée.
     * Chevauchement : dateDebut < fin ET dateFin > debut.
     */
    @Query("""
            SELECT v FROM Vehicule v
            JOIN v.agence a
            WHERE a.ville = :ville
              AND v.categorie = :categorie
              AND NOT EXISTS (
                  SELECT r FROM Reservation r
                  WHERE r.vehicule = v
                    AND r.dateDebut < :dateFin
                    AND r.dateFin > :dateDebut
              )
            """)
    List<Vehicule> findVehiculesDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);
}
