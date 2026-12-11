package tn.esprit.autoloc.service;

import java.util.List;

import tn.esprit.autoloc.dto.ClientRequestDTO;
import tn.esprit.autoloc.dto.ClientResponseDTO;
import tn.esprit.autoloc.dto.TopClientProjection;

public interface IClientService {

    ClientResponseDTO create(ClientRequestDTO dto);

    ClientResponseDTO findById(Long id);

    List<ClientResponseDTO> findAll();

    ClientResponseDTO update(Long id, ClientRequestDTO dto);

    void deleteById(Long id);

    /** Top 5 des clients par nombre de réservations (partie B.4). */
    List<TopClientProjection> top5ClientsParReservations();
}
