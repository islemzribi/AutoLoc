package tn.esprit.autoloc.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.dto.AgenceRequestDTO;
import tn.esprit.autoloc.dto.AgenceResponseDTO;
import tn.esprit.autoloc.dto.ChiffreAffairesProjection;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.AgenceMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;

@Service
@RequiredArgsConstructor
@Transactional
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    @Override
    public AgenceResponseDTO create(AgenceRequestDTO dto) {
        Agence agence = agenceMapper.toEntity(dto);
        return agenceMapper.toDTO(agenceRepository.save(agence));
    }

    @Override
    @Transactional(readOnly = true)
    public AgenceResponseDTO findById(Long id) {
        return agenceMapper.toDTO(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceResponseDTO> findAll() {
        return agenceRepository.findAll().stream()
                .map(agenceMapper::toDTO)
                .toList();
    }

    @Override
    public AgenceResponseDTO update(Long id, AgenceRequestDTO dto) {
        Agence agence = findEntity(id);
        agenceMapper.updateEntity(agence, dto);
        return agenceMapper.toDTO(agenceRepository.save(agence));
    }

    @Override
    public void deleteById(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }
        agenceRepository.deleteById(id);
    }

    /**
     * Agences possédant au moins un contrat dont le montant total dépasse le
     * seuil fourni (requête dérivée A.3, avec Distinct).
     */
    @Override
    @Transactional(readOnly = true)
    public List<AgenceResponseDTO> findAgencesContratMontantSuperieur(BigDecimal montant) {
        if (montant == null) {
            throw new IllegalArgumentException("Le montant est obligatoire");
        }
        return agenceRepository
                .findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)
                .stream()
                .map(agenceMapper::toDTO)
                .toList();
    }

    /**
     * Chiffre d'affaires par agence, agrégé en base (requête JPQL B.2).
     */
    @Override
    @Transactional(readOnly = true)
    public List<ChiffreAffairesProjection> chiffreAffairesParAgence() {
        return agenceRepository.calculerChiffreAffairesParAgence();
    }

    private Agence findEntity(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }
}
