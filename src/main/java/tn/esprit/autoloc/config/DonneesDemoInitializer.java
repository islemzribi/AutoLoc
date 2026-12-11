package tn.esprit.autoloc.config;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

/**
 * Jeu de données de démonstration (partie D).
 * L'initialisation n'a lieu que si la base est vide afin d'éviter les doublons
 * à chaque démarrage. Les dates sont relatives au jour courant pour que les
 * contrats « proches de l'échéance » restent pertinents.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.data.init.enabled", havingValue = "true", matchIfMissing = true)
public class DonneesDemoInitializer implements CommandLineRunner {

    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;
    private final IReservationRepository reservationRepository;
    private final IContratRepository contratRepository;

    private final LocalDate today = LocalDate.now();

    @Override
    @Transactional
    public void run(String... args) {
        if (agenceRepository.count() > 0 || clientRepository.count() > 0) {
            log.info("Données existantes détectées : initialisation de démonstration ignorée.");
            return;
        }
        log.info("Initialisation du jeu de données de démonstration AutoLoc...");
        seed();
        log.info("Jeu de données de démonstration créé : {} agences, {} véhicules, {} clients, {} réservations, {} contrats.",
                agenceRepository.count(), vehiculeRepository.count(), clientRepository.count(),
                reservationRepository.count(), contratRepository.count());
    }

    private void seed() {
        // ===== Agences / villes =====
        Agence tunis = agence("AutoLoc Tunis Centre", "Tunis", "12 avenue Habib Bourguiba", "71234567");
        Agence sousse = agence("AutoLoc Sousse Marina", "Sousse", "Port El Kantaoui", "73234567");
        Agence sfax = agence("AutoLoc Sfax Centre", "Sfax", "Rue de la République", "74234567");

        // ===== Véhicules / catégories =====
        Vehicule v1 = vehicule("TU-1001", "Renault", "Clio", CategorieVehicule.CITADINE, 45, tunis);
        Vehicule v2 = vehicule("TU-1002", "Peugeot", "508", CategorieVehicule.BERLINE, 80, tunis);
        Vehicule v3 = vehicule("TU-1003", "Dacia", "Duster", CategorieVehicule.SUV, 120, tunis);
        Vehicule v4 = vehicule("SO-2001", "Citroën", "C3", CategorieVehicule.CITADINE, 40, sousse);
        Vehicule v5 = vehicule("SO-2002", "Volkswagen", "Passat", CategorieVehicule.BERLINE, 85, sousse);
        Vehicule v6 = vehicule("SF-3001", "Hyundai", "Tucson", CategorieVehicule.SUV, 110, sfax);
        Vehicule v7 = vehicule("TU-1004", "Toyota", "Yaris", CategorieVehicule.CITADINE, 50, tunis);

        // ===== Clients (6) : 6, 5, 4, 3, 2, 1 réservations =====
        Client c1 = client("Ben Ali", "Ahmed", "ahmed.benali@mail.tn", "P001");
        Client c2 = client("Trabelsi", "Fatma", "fatma.trabelsi@mail.tn", "P002");
        Client c3 = client("Gharbi", "Mohamed", "mohamed.gharbi@mail.tn", "P003");
        Client c4 = client("Bouazizi", "Salma", "salma.bouazizi@mail.tn", "P004");
        Client c5 = client("Jlassi", "Karim", "karim.jlassi@mail.tn", "P005");
        Client c6 = client("Ben Salah", "Nour", "nour.bensalah@mail.tn", "P006");

        // ===== Client 1 : 6 réservations (dont 3 sur le véhicule v1) =====
        reservationAvecContrat(c1, v1, today.minusDays(30), today.minusDays(27), StatutReservation.TERMINEE, 360);
        reservationAvecContrat(c1, v1, today.minusDays(20), today.minusDays(17), StatutReservation.TERMINEE, 400);
        reservationAvecContrat(c1, v1, today.plusDays(14), today.plusDays(15), StatutReservation.CONFIRMEE, 90);
        reservationAvecContrat(c1, v1, today.plusDays(6), today.plusDays(7), StatutReservation.CONFIRMEE, 250);
        reservationAvecContrat(c1, v2, today.plusDays(1), today.plusDays(4), StatutReservation.CONFIRMEE, 320);
        reservationAvecContrat(c1, v3, today.plusDays(10), today.plusDays(12), StatutReservation.CONFIRMEE, 240);

        // ===== Client 2 : 5 réservations (dont une échéance à J+1) =====
        reservationAvecContrat(c2, v7, today.minusDays(2), today.plusDays(1), StatutReservation.CONFIRMEE, 150);
        reservationAvecContrat(c2, v4, today.minusDays(5), today.minusDays(3), StatutReservation.TERMINEE, 120);
        reservationAvecContrat(c2, v5, today.plusDays(5), today.plusDays(8), StatutReservation.CONFIRMEE, 255);
        reservationAvecContrat(c2, v2, today.plusDays(30), today.plusDays(32), StatutReservation.CONFIRMEE, 160);
        reservationAvecContrat(c2, v3, today.minusDays(40), today.minusDays(38), StatutReservation.TERMINEE, 240);

        // ===== Client 3 : 4 réservations (dont une échéance aujourd'hui et un chevauchement) =====
        reservationAvecContrat(c3, v1, today.minusDays(1), today, StatutReservation.CONFIRMEE, 45);
        reservationAvecContrat(c3, v6, today.minusDays(6), today.minusDays(4), StatutReservation.TERMINEE, 220);
        // Chevauche la période de recherche du véhicule v7 (Tunis, CITADINE, J+10 -> J+12).
        reservationAvecContrat(c3, v7, today.plusDays(10), today.plusDays(11), StatutReservation.CONFIRMEE, 45);
        reservationAvecContrat(c3, v2, today.plusDays(15), today.plusDays(18), StatutReservation.CONFIRMEE, 240);

        // ===== Client 4 : 3 réservations =====
        reservationAvecContrat(c4, v5, today.minusDays(15), today.minusDays(13), StatutReservation.TERMINEE, 255);
        reservationAvecContrat(c4, v4, today.plusDays(7), today.plusDays(9), StatutReservation.CONFIRMEE, 120);
        reservationAvecContrat(c4, v6, today.minusDays(25), today.minusDays(22), StatutReservation.TERMINEE, 330);

        // ===== Client 5 : 2 réservations =====
        reservationAvecContrat(c5, v3, today.plusDays(2), today.plusDays(3), StatutReservation.CONFIRMEE, 240);
        reservationAvecContrat(c5, v1, today.minusDays(50), today.minusDays(48), StatutReservation.TERMINEE, 90);

        // ===== Client 6 : 1 réservation =====
        reservationAvecContrat(c6, v2, today.plusDays(40), today.plusDays(42), StatutReservation.CONFIRMEE, 160);
    }

    private Agence agence(String nom, String ville, String adresse, String telephone) {
        Agence agence = new Agence();
        agence.setNom(nom);
        agence.setVille(ville);
        agence.setAdresse(adresse);
        agence.setTelephone(telephone);
        return agenceRepository.save(agence);
    }

    private Vehicule vehicule(String immatriculation, String marque, String modele,
            CategorieVehicule categorie, long tarif, Agence agence) {
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation(immatriculation);
        vehicule.setMarque(marque);
        vehicule.setModele(modele);
        vehicule.setCategorie(categorie);
        vehicule.setTarifJournalier(BigDecimal.valueOf(tarif));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setAgence(agence);
        return vehiculeRepository.save(vehicule);
    }

    private Client client(String nom, String prenom, String email, String permis) {
        Client client = new Client();
        client.setNom(nom);
        client.setPrenom(prenom);
        client.setEmail(email);
        client.setTelephone("+216" + (10000000 + Math.abs(email.hashCode() % 90000000)));
        client.setNumPermis(permis);
        client.setDateInscription(today.minusDays(120));
        return clientRepository.save(client);
    }

    private void reservationAvecContrat(Client client, Vehicule vehicule,
            LocalDate debut, LocalDate fin, StatutReservation statut, long montant) {
        Reservation reservation = new Reservation();
        reservation.setDateDebut(debut);
        reservation.setDateFin(fin);
        reservation.setStatut(statut);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        Reservation saved = reservationRepository.save(reservation);

        Contrat contrat = new Contrat();
        contrat.setDateSignature(debut);
        contrat.setMontantTotal(BigDecimal.valueOf(montant));
        contrat.setValide(statut == StatutReservation.TERMINEE);
        contrat.setReservation(saved);
        contratRepository.save(contrat);
    }
}
