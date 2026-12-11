package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.dto.VehiculeResponseDTO;

public interface IVehiculeService {

    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    VehiculeResponseDTO findById(Long id);

    List<VehiculeResponseDTO> findAll();

    VehiculeResponseDTO update(Long id, VehiculeRequestDTO dto);

    void deleteById(Long id);

    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);

    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);

    /** Véhicules disponibles par ville, catégorie et période (partie B.1). */
    List<VehiculeResponseDTO> rechercherVehiculesDisponibles(
            String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin);
}
