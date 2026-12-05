package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.dto.EntrepriseDto;
import tn.esprit.backend.dto.EquipeDto;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EquipeControllerTest {

    @Test
    void shouldCoverAllOperationsAndConversions() {
        IEquipeService service = mock(IEquipeService.class);
        EquipeController controller = new EquipeController(service);

        EntrepriseDto entrepriseDto =
                new EntrepriseDto(2L, "Entreprise A", "Tunis");
        EquipeDto dto = new EquipeDto(1L, "Equipe A", "Cloud", entrepriseDto);

        when(service.addEquipe(any(Equipe.class))).thenAnswer(inv -> {
            Equipe e = inv.getArgument(0);
            e.getEntreprise().setNom("Entreprise A");
            e.getEntreprise().setAdresse("Tunis");
            return e;
        });

        assertEquals(dto, controller.addEquipe(dto));

        EquipeDto dtoSansEntreprise =
                new EquipeDto(1L, "Equipe A", "Cloud", null);

        when(service.updateEquipe(any(Equipe.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        assertEquals(dtoSansEntreprise, controller.updateEquipe(dtoSansEntreprise));

        // Entreprise présente mais sans ID : branche non exécutée dans toEntity()
        EquipeDto entrepriseSansId = new EquipeDto(
                1L, "Equipe B", "DevOps",
                new EntrepriseDto(null, "Entreprise B", "Sousse"));

        assertEquals(new EquipeDto(1L, "Equipe B", "DevOps", null),
                controller.updateEquipe(entrepriseSansId));

        controller.deleteEquipe(1L);
        verify(service).deleteEquipe(1L);

        Entreprise entreprise = Entreprise.builder()
                .id(2L).nom("Entreprise A").adresse("Tunis").build();

        Equipe equipe = Equipe.builder()
                .id(1L).nom("Equipe A").specialite("Cloud").build();
        equipe.setEntreprise(entreprise);

        when(service.getEquipeById(1L)).thenReturn(equipe);
        assertEquals(dto, controller.getEquipeById(1L));

        when(service.getEquipeById(2L)).thenReturn(null);
        assertNull(controller.getEquipeById(2L));

        when(service.getAllEquipes()).thenReturn(List.of(equipe));
        assertEquals(List.of(dto), controller.getAllEquipes());

        when(service.getEquipesByEntreprise(2L)).thenReturn(List.of(equipe));
        assertEquals(List.of(dto), controller.getEquipesByEntreprise(2L));

        when(service.assignEquipeToEntreprise(1L, 2L)).thenReturn(equipe);
        assertEquals(dto, controller.assignEquipeToEntreprise(1L, 2L));

        when(service.assignEquipeToProjet(1L, 3L)).thenReturn(equipe);
        assertEquals(dto, controller.assignEquipeToProjet(1L, 3L));
    }
}
