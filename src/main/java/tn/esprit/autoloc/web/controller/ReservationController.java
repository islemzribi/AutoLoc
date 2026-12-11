package tn.esprit.autoloc.web.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.esprit.autoloc.dto.ReservationRequestDTO;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.service.IReservationService;

/**
 * Endpoints REST de gestion des réservations (uniquement des DTO en entrée/sortie).
 */
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;

    @GetMapping
    public List<ReservationResponseDTO> findAll() {
        return reservationService.findAll();
    }

    @GetMapping("/{id}")
    public ReservationResponseDTO findById(@PathVariable Long id) {
        return reservationService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO create(@Valid @RequestBody ReservationRequestDTO dto) {
        return reservationService.create(dto);
    }

    @PutMapping("/{id}")
    public ReservationResponseDTO update(@PathVariable Long id, @Valid @RequestBody ReservationRequestDTO dto) {
        return reservationService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        reservationService.deleteById(id);
    }

    /**
     * Partie A.2 : réservations d'un client pour un véhicule, filtrées sur la
     * date de fin et triées par date de fin décroissante.
     */
    @GetMapping("/recherche")
    @Operation(summary = "Réservations d'un client pour un véhicule sur une période",
            description = "Filtre sur la date de fin comprise entre dateDebut et dateFin, tri décroissant sur la date de fin.")
    public List<ReservationResponseDTO> rechercherParClientEtVehicule(
            @Parameter(description = "Identifiant du client", example = "1") @RequestParam Long clientId,
            @Parameter(description = "Identifiant du véhicule", example = "1") @RequestParam Long vehiculeId,
            @Parameter(description = "Date de début (ISO date-time)", example = "2026-01-01T00:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @Parameter(description = "Date de fin (ISO date-time)", example = "2026-12-31T23:59:59")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin) {
        return reservationService.rechercherParClientEtVehicule(
                clientId, vehiculeId, dateDebut.toLocalDate(), dateFin.toLocalDate());
    }

    @PutMapping("/{id}/client")
    public ReservationResponseDTO affecterReservationAClient(@PathVariable Long id,
            @RequestParam String nom, @RequestParam String prenom) {
        return reservationService.affecterReservationAClient(id, nom, prenom);
    }

    @PostMapping("/avec-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @Valid @RequestBody ReservationWithContratRequestDTO dto) {
        return reservationService.creerReservationEtContratAssocie(dto);
    }
}
