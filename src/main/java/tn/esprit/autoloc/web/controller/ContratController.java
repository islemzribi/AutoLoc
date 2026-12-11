package tn.esprit.autoloc.web.controller;

import java.time.LocalDate;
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
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.ContratEcheanceDTO;
import tn.esprit.autoloc.dto.ContratRequestDTO;
import tn.esprit.autoloc.dto.ContratResponseDTO;
import tn.esprit.autoloc.service.IContratService;

/**
 * Endpoints REST de gestion des contrats (uniquement des DTO en entrée/sortie).
 */
@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;

    @GetMapping
    public List<ContratResponseDTO> findAll() {
        return contratService.findAll();
    }

    @GetMapping("/{id}")
    public ContratResponseDTO findById(@PathVariable Long id) {
        return contratService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratResponseDTO create(@Valid @RequestBody ContratRequestDTO dto) {
        return contratService.create(dto);
    }

    @PutMapping("/{id}")
    public ContratResponseDTO update(@PathVariable Long id, @Valid @RequestBody ContratRequestDTO dto) {
        return contratService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        contratService.deleteById(id);
    }

    /**
     * Partie A.1 : contrats d'un client recherché par nom et prénom.
     */
    @GetMapping("/client")
    @Operation(summary = "Contrats d'un client (nom + prénom)",
            description = "Retourne les contrats dont la réservation appartient au client identifié par son nom et son prénom.")
    public List<ContratResponseDTO> findByClient(
            @Parameter(description = "Nom du client", example = "Ben Ali") @RequestParam String nom,
            @Parameter(description = "Prénom du client", example = "Ahmed") @RequestParam String prenom) {
        return contratService.findByClientNomAndPrenom(nom, prenom);
    }

    /**
     * Partie B.3 : contrats dont la réservation arrive à échéance sous N heures.
     */
    @GetMapping("/echeance")
    @Operation(summary = "Contrats proches de l'échéance",
            description = "Retourne les contrats dont la date de fin de réservation tombe entre maintenant et maintenant + N heures.")
    public List<ContratEcheanceDTO> findEcheanceProche(
            @Parameter(description = "Nombre d'heures à venir", example = "48")
            @RequestParam(defaultValue = "48") int heures) {
        return contratService.findContratsEcheanceProche(heures);
    }

    @PostMapping("/affecter")
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO affecterContratAReservation(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }
}
