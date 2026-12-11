package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.util.List;

import tn.esprit.autoloc.dto.AgenceRequestDTO;
import tn.esprit.autoloc.dto.AgenceResponseDTO;
import tn.esprit.autoloc.dto.ChiffreAffairesProjection;

public interface IAgenceService {

    AgenceResponseDTO create(AgenceRequestDTO dto);

    AgenceResponseDTO findById(Long id);

    List<AgenceResponseDTO> findAll();

    AgenceResponseDTO update(Long id, AgenceRequestDTO dto);

    void deleteById(Long id);

    /** Agences ayant un contrat dont le montant dépasse le seuil (partie A.3). */
    List<AgenceResponseDTO> findAgencesContratMontantSuperieur(BigDecimal montant);

    /** Chiffre d'affaires agrégé par agence (partie B.2). */
    List<ChiffreAffairesProjection> chiffreAffairesParAgence();
}
