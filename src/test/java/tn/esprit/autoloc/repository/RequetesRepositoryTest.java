package tn.esprit.autoloc.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.ChiffreAffairesProjection;
import tn.esprit.autoloc.dto.TopClientProjection;

/**
 * Tests @DataJpaTest couvrant chaque requête des parties A et B.
 * La base est une base H2 embarquée créée pour le test.
 */
@DataJpaTest
class RequetesRepositoryTest {

    @Autowired
    private IAgenceRepository agenceRepository;
    @Autowired
    private IVehiculeRepository vehiculeRepository;
    @Autowired
    private IClientRepository clientRepository;
    @Autowired
    private IReservationRepository reservationRepository;
    @Autowired
    private IContratRepository contratRepository;

    private LocalDate today;
    private Agence tunis;
    private Agence sousse;
    private Vehicule vt1;
    private Vehicule vt2;
    private Client c1;
    private Reservation reservationSousseProche;

    @BeforeEach
    void setUp() {
        today = LocalDate.now();

        tunis = agence("AutoLoc Tunis", "Tunis");
        sousse = agence("AutoLoc Sousse", "Sousse");

        vt1 = vehicule("TU-1", CategorieVehicule.CITADINE, tunis);
        vt2 = vehicule("TU-2", CategorieVehicule.CITADINE, tunis);
        Vehicule vt3 = vehicule("TU-3", CategorieVehicule.SUV, tunis);
        Vehicule vs1 = vehicule("SO-1", CategorieVehicule.CITADINE, sousse);

        c1 = client("Ben Ali", "Ahmed", "P001");
        Client c2 = client("Trabelsi", "Fatma", "P002");
        Client c3 = client("Gharbi", "Mohamed", "P003");
        Client c4 = client("Bouazizi", "Salma", "P004");
        Client c5 = client("Jlassi", "Karim", "P005");
        Client c6 = client("Ben Salah", "Nour", "P006");

        reservationEtContrat(c1, vt1, today.plusDays(1), today.plusDays(5), 200);
        reservationEtContrat(c1, vt1, today.plusDays(6), today.plusDays(7), 250);
        reservationEtContrat(c1, vt1, today.plusDays(14), today.plusDays(15), 300);
        reservationEtContrat(c2, vt2, today.plusDays(9), today.plusDays(11), 150);
        reservationEtContrat(c3, vt3, today.plusDays(8), today.plusDays(10), 400);
        reservationEtContrat(c4, vs1, today.minusDays(2), today.minusDays(1), 100);
        reservationSousseProche = reservationEtContrat(c5, vs1, today, today.plusDays(2), 50);
        reservationEtContrat(c6, vt1, today.plusDays(20), today.plusDays(21), 80);
    }

    @Test
    void a1_contratsParClientNomEtPrenom() {
        List<Contrat> contrats = contratRepository
                .findByReservationClientNomAndReservationClientPrenom("Ben Ali", "Ahmed");

        assertThat(contrats).hasSize(3);
        assertThat(contrats).allSatisfy(contrat ->
                assertThat(contrat.getReservation().getClient().getIdClient()).isEqualTo(c1.getIdClient()));
    }

    @Test
    void a2_reservationsClientVehiculeEntreDeuxDatesTrieesDesc() {
        List<Reservation> reservations = reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        c1.getIdClient(), vt1.getIdVehicule(), today, today.plusDays(10));

        assertThat(reservations).hasSize(2);
        assertThat(reservations.get(0).getDateFin()).isEqualTo(today.plusDays(7));
        assertThat(reservations.get(1).getDateFin()).isEqualTo(today.plusDays(5));
    }

    @Test
    void a3_agencesAvecContratMontantSuperieurSansDoublon() {
        List<Agence> agences = agenceRepository
                .findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal.valueOf(200));

        assertThat(agences).hasSize(1);
        assertThat(agences.get(0).getIdAgence()).isEqualTo(tunis.getIdAgence());
    }

    @Test
    void b1_vehiculesDisponiblesSansChevauchement() {
        List<Vehicule> disponibles = vehiculeRepository.findVehiculesDisponibles(
                "Tunis", CategorieVehicule.CITADINE, today.plusDays(10), today.plusDays(12));

        assertThat(disponibles).hasSize(1);
        assertThat(disponibles.get(0).getIdVehicule()).isEqualTo(vt1.getIdVehicule());
    }

    @Test
    void b2_chiffreAffairesParAgence() {
        List<ChiffreAffairesProjection> resultats = agenceRepository.calculerChiffreAffairesParAgence();

        assertThat(resultats).hasSize(2);
        assertThat(resultats)
                .filteredOn(ligne -> ligne.agenceId().equals(tunis.getIdAgence()))
                .singleElement()
                .satisfies(ligne -> assertThat(ligne.chiffreAffaires())
                        .isEqualByComparingTo(BigDecimal.valueOf(1380)));
        assertThat(resultats)
                .filteredOn(ligne -> ligne.agenceId().equals(sousse.getIdAgence()))
                .singleElement()
                .satisfies(ligne -> assertThat(ligne.chiffreAffaires())
                        .isEqualByComparingTo(BigDecimal.valueOf(150)));
    }

    @Test
    void b3_contratsEcheanceProche() {
        List<Contrat> contrats = contratRepository
                .findByReservationDateFinBetween(today, today.plusDays(2));

        assertThat(contrats).hasSize(1);
        assertThat(contrats.get(0).getReservation().getIdReservation())
                .isEqualTo(reservationSousseProche.getIdReservation());
    }

    @Test
    void b4_top5ClientsParNombreDeReservations() {
        List<TopClientProjection> top = clientRepository
                .findTopClientsParReservations(PageRequest.of(0, 5));

        assertThat(top).hasSize(5);
        assertThat(top.get(0).clientId()).isEqualTo(c1.getIdClient());
        assertThat(top.get(0).nombreReservations()).isEqualTo(3L);
        assertThat(top)
                .extracting(TopClientProjection::nombreReservations)
                .isSortedAccordingTo((a, b) -> Long.compare(b, a));
    }

    private Agence agence(String nom, String ville) {
        Agence agence = new Agence();
        agence.setNom(nom);
        agence.setVille(ville);
        agence.setAdresse("Adresse " + ville);
        agence.setTelephone("71000000");
        return agenceRepository.save(agence);
    }

    private Vehicule vehicule(String immatriculation, CategorieVehicule categorie, Agence agence) {
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation(immatriculation);
        vehicule.setMarque("Marque");
        vehicule.setModele("Modele");
        vehicule.setCategorie(categorie);
        vehicule.setTarifJournalier(BigDecimal.valueOf(50));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setAgence(agence);
        return vehiculeRepository.save(vehicule);
    }

    private Client client(String nom, String prenom, String permis) {
        Client client = new Client();
        client.setNom(nom);
        client.setPrenom(prenom);
        client.setEmail(prenom.toLowerCase() + "@mail.tn");
        client.setTelephone("+21670000000");
        client.setNumPermis(permis);
        client.setDateInscription(today.minusDays(10));
        return clientRepository.save(client);
    }

    private Reservation reservationEtContrat(Client client, Vehicule vehicule,
            LocalDate debut, LocalDate fin, long montant) {
        Reservation reservation = new Reservation();
        reservation.setDateDebut(debut);
        reservation.setDateFin(fin);
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        Reservation saved = reservationRepository.save(reservation);

        Contrat contrat = new Contrat();
        contrat.setDateSignature(debut);
        contrat.setMontantTotal(BigDecimal.valueOf(montant));
        contrat.setValide(true);
        contrat.setReservation(saved);
        contratRepository.save(contrat);
        return saved;
    }
}
