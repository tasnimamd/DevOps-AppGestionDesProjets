package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.dto.ProjetDto;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetControllerTest {

    @Test
    void shouldCoverAllOperationsAndConversions() {
        IProjetService service = mock(IProjetService.class);
        ProjetController controller = new ProjetController(service);

        ProjetDto dto = new ProjetDto(1L, "Projet DevOps");

        when(service.addProjet(any(Projet.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        when(service.updateProjet(any(Projet.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        assertEquals(dto, controller.addProjet(dto));
        assertEquals(dto, controller.updateProjet(dto));

        controller.deleteProjet(1L);
        verify(service).deleteProjet(1L);

        Projet projet = Projet.builder()
                .id(1L).sujet("Projet DevOps").build();

        when(service.getProjetById(1L)).thenReturn(projet);
        assertEquals(dto, controller.getProjetById(1L));

        when(service.getProjetById(2L)).thenReturn(null);
        assertNull(controller.getProjetById(2L));

        when(service.getAllProjets()).thenReturn(List.of(projet));
        assertEquals(List.of(dto), controller.getAllProjets());
    }
}
