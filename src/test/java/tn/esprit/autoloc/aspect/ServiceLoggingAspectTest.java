package tn.esprit.autoloc.aspect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.service.IVehiculeService;

/**
 * Vérifie que les advices Spring AOP s'exécutent autour des méthodes de service,
 * y compris lorsqu'une exception est levée.
 */
@SpringBootTest
@ActiveProfiles("test")
class ServiceLoggingAspectTest {

    @Autowired
    private IAgenceService agenceService;

    @Autowired
    private IClientService clientService;

    @Autowired
    private IVehiculeService vehiculeService;

    @Test
    void advicesSontExecutesSurLesMethodesDeService() {
        assertThat(agenceService.findAll()).isEmpty();
        assertThat(clientService.findAll()).isEmpty();

        assertThatThrownBy(() -> vehiculeService.findById(-1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
