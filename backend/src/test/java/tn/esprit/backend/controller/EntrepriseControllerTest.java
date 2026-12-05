package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.dto.EntrepriseDto;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntrepriseControllerTest {

    @Test
    void shouldCoverAllOperationsAndConversions() {
        IEntrepriseService service = mock(IEntrepriseService.class);
        EntrepriseController controller = new EntrepriseController(service);

        EntrepriseDto dto = new EntrepriseDto(1L, "Entreprise A", "Tunis");
        when(service.addEntreprise(any(Entreprise.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(service.updateEntreprise(any(Entreprise.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        assertEquals(dto, controller.addEntreprise(dto));
        assertEquals(dto, controller.updateEntreprise(dto));

        controller.deleteEntreprise(1L);
        verify(service).deleteEntreprise(1L);

        Entreprise entreprise = Entreprise.builder()
                .id(1L).nom("Entreprise A").adresse("Tunis").build();

        when(service.getEntrepriseById(1L)).thenReturn(entreprise);
        assertEquals(dto, controller.getEntrepriseById(1L));

        when(service.getEntrepriseById(2L)).thenReturn(null);
        assertNull(controller.getEntrepriseById(2L));

        when(service.getAllEntreprises()).thenReturn(List.of(entreprise));
        assertEquals(List.of(dto), controller.getAllEntreprises());
    }
}
