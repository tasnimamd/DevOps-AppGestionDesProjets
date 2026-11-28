package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ServiceImplTest {

    @Test
    void entrepriseService_shouldCoverCrudOperations() {
        EntrepriseRepository repository = mock(EntrepriseRepository.class);
        EntrepriseServiceImpl service = new EntrepriseServiceImpl(repository);
        Entreprise entreprise = new Entreprise();
        entreprise.setId(1L);

        when(repository.save(entreprise)).thenReturn(entreprise);
        assertSame(entreprise, service.addEntreprise(entreprise));
        assertSame(entreprise, service.updateEntreprise(entreprise));

        service.deleteEntreprise(1L);
        verify(repository).deleteById(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(entreprise));
        assertSame(entreprise, service.getEntrepriseById(1L));
        when(repository.findById(2L)).thenReturn(Optional.empty());
        assertNull(service.getEntrepriseById(2L));

        when(repository.findAll()).thenReturn(List.of(entreprise));
        assertEquals(1, service.getAllEntreprises().size());
    }

    @Test
    void projetService_shouldCoverCrudOperations() {
        ProjetRepository repository = mock(ProjetRepository.class);
        ProjetServiceImpl service = new ProjetServiceImpl(repository);
        Projet projet = new Projet();
        projet.setId(1L);

        when(repository.save(projet)).thenReturn(projet);
        assertSame(projet, service.addProjet(projet));
        assertSame(projet, service.updateProjet(projet));

        service.deleteProjet(1L);
        verify(repository).deleteById(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(projet));
        assertSame(projet, service.getProjetById(1L));
        when(repository.findById(2L)).thenReturn(Optional.empty());
        assertNull(service.getProjetById(2L));

        when(repository.findAll()).thenReturn(List.of(projet));
        assertEquals(1, service.getAllProjets().size());
    }

    @Test
    void equipeService_shouldCoverCrudAndAssignments() {
        EquipeRepository equipeRepository = mock(EquipeRepository.class);
        EntrepriseRepository entrepriseRepository = mock(EntrepriseRepository.class);
        ProjetRepository projetRepository = mock(ProjetRepository.class);
        EquipeServiceImpl service = new EquipeServiceImpl(
                equipeRepository, entrepriseRepository, projetRepository);

        Equipe equipe = new Equipe();
        equipe.setId(1L);
        equipe.setProjets(new ArrayList<>());
        Entreprise entreprise = new Entreprise();
        entreprise.setId(2L);
        Projet projet = new Projet();
        projet.setId(3L);

        when(equipeRepository.save(equipe)).thenReturn(equipe);
        assertSame(equipe, service.addEquipe(equipe));
        assertSame(equipe, service.updateEquipe(equipe));

        service.deleteEquipe(1L);
        verify(equipeRepository).deleteById(1L);

        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        assertSame(equipe, service.getEquipeById(1L));
        when(equipeRepository.findById(2L)).thenReturn(Optional.empty());
        assertNull(service.getEquipeById(2L));

        when(equipeRepository.findAll()).thenReturn(List.of(equipe));
        assertEquals(1, service.getAllEquipes().size());
        when(equipeRepository.findByEntrepriseId(2L)).thenReturn(List.of(equipe));
        assertEquals(1, service.getEquipesByEntreprise(2L).size());

        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        assertSame(equipe, service.assignEquipeToEntreprise(1L, 2L));
        assertSame(entreprise, equipe.getEntreprise());

        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        assertSame(equipe, service.assignEquipeToProjet(1L, 3L));
        assertTrue(equipe.getProjets().contains(projet));
    }

    @Test
    void projetDetailleService_shouldCoverCrudAndAssignment() {
        ProjetDetailleRepository detailleRepository = mock(ProjetDetailleRepository.class);
        ProjetRepository projetRepository = mock(ProjetRepository.class);
        ProjetDetailleServiceImpl service = new ProjetDetailleServiceImpl(
                detailleRepository, projetRepository);

        ProjetDetaille detaille = new ProjetDetaille();
        detaille.setId(1L);
        Projet projet = new Projet();
        projet.setId(2L);

        when(detailleRepository.save(detaille)).thenReturn(detaille);
        assertSame(detaille, service.addProjetDetaille(detaille));
        assertSame(detaille, service.updateProjetDetaille(detaille));

        service.deleteProjetDetaille(1L);
        verify(detailleRepository).deleteById(1L);

        when(detailleRepository.findById(1L)).thenReturn(Optional.of(detaille));
        assertSame(detaille, service.getProjetDetailleById(1L));
        when(detailleRepository.findById(3L)).thenReturn(Optional.empty());
        assertNull(service.getProjetDetailleById(3L));

        when(detailleRepository.findAll()).thenReturn(List.of(detaille));
        assertEquals(1, service.getAllProjetsDetailles().size());
        when(detailleRepository.findByProjetId(2L)).thenReturn(List.of(detaille));
        assertEquals(1, service.getProjetDetaillesByProjet(2L).size());

        when(detailleRepository.findById(1L)).thenReturn(Optional.of(detaille));
        when(projetRepository.findById(2L)).thenReturn(Optional.of(projet));
        assertSame(detaille, service.assignProjetDetailleToProjet(1L, 2L));
        assertSame(projet, detaille.getProjet());
    }
}
