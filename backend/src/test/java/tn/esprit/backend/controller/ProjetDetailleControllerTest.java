package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.dto.ProjetDetailleDto;
import tn.esprit.backend.dto.ProjetDto;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetDetailleControllerTest {

    @Test
    void shouldCoverAllOperationsAndConversions() {
        IProjetDetailleService service = mock(IProjetDetailleService.class);
        ProjetDetailleController controller =
                new ProjetDetailleController(service);

        LocalDate date = LocalDate.of(2026, 1, 15);
        ProjetDto projetDto = new ProjetDto(10L, "Projet DevOps");

        ProjetDetailleDto dto = new ProjetDetailleDto(
                1L, "Description", "Java", 1500.0, date, projetDto);

        when(service.addProjetDetaille(any(ProjetDetaille.class)))
                .thenAnswer(inv -> {
                    ProjetDetaille detaille = inv.getArgument(0);
                    detaille.getProjet().setSujet("Projet DevOps");
                    return detaille;
                });

        assertEquals(dto, controller.addProjetDetaille(dto));

        ProjetDetailleDto dtoSansProjet = new ProjetDetailleDto(
                2L, "Autre description", "Angular",
                2000.0, date, null);

        when(service.updateProjetDetaille(any(ProjetDetaille.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        assertEquals(dtoSansProjet,
                controller.updateProjetDetaille(dtoSansProjet));

        // Projet présent mais sans ID
        ProjetDetailleDto projetSansId = new ProjetDetailleDto(
                3L, "Description 3", "Spring",
                3000.0, date, new ProjetDto(null, "Sans ID"));

        assertEquals(new ProjetDetailleDto(
                        3L, "Description 3", "Spring",
                        3000.0, date, null),
                controller.updateProjetDetaille(projetSansId));

        controller.deleteProjetDetaille(1L);
        verify(service).deleteProjetDetaille(1L);

        Projet projet = Projet.builder()
                .id(10L).sujet("Projet DevOps").build();

        ProjetDetaille detaille = ProjetDetaille.builder()
                .id(1L)
                .description("Description")
                .technologie("Java")
                .coutProvisoire(1500.0)
                .dateDebut(date)
                .build();

        detaille.setProjet(projet);

        when(service.getProjetDetailleById(1L)).thenReturn(detaille);
        assertEquals(dto, controller.getProjetDetailleById(1L));

        when(service.getProjetDetailleById(2L)).thenReturn(null);
        assertNull(controller.getProjetDetailleById(2L));

        when(service.getAllProjetsDetailles()).thenReturn(List.of(detaille));
        assertEquals(List.of(dto), controller.getAllProjetsDetailles());

        when(service.getProjetDetaillesByProjet(10L))
                .thenReturn(List.of(detaille));
        assertEquals(List.of(dto),
                controller.getProjetDetaillesByProjet(10L));

        when(service.assignProjetDetailleToProjet(1L, 10L))
                .thenReturn(detaille);

        assertEquals(dto,
                controller.assignProjetDetailleToProjet(1L, 10L));
    }
}
