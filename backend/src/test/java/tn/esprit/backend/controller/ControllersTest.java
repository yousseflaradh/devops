package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.*;
import tn.esprit.backend.entity.*;
import tn.esprit.backend.service.*;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ControllersTest {

    @Mock IEntrepriseService entrepriseService;
    @Mock IEquipeService equipeService;
    @Mock IProjetService projetService;
    @Mock IProjetDetailleService projetDetailleService;

    @Test
    void entrepriseController_crud() {
        EntrepriseController c = new EntrepriseController(entrepriseService);
        when(entrepriseService.addEntreprise(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("ESPRIT", c.addEntreprise(new EntrepriseDto(null, "ESPRIT", "Ariana")).getNom());

        Entreprise existing = Entreprise.builder().id(1L).nom("Old").build();
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(existing);
        when(entrepriseService.updateEntreprise(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("New", c.updateEntreprise(new EntrepriseDto(1L, "New", "Tunis")).getNom());
        assertEquals("X", c.updateEntreprise(new EntrepriseDto(null, "X", "Y")).getNom());

        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(existing));
        assertEquals(1, c.getAllEntreprises().size());
        assertSame(existing, c.getEntrepriseById(1L));
        c.deleteEntreprise(1L);
        verify(entrepriseService).deleteEntreprise(1L);
    }

    @Test
    void projetController_crud() {
        ProjetController c = new ProjetController(projetService);
        when(projetService.addProjet(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("CI", c.addProjet(new ProjetDto(null, "CI")).getSujet());

        Projet existing = Projet.builder().id(2L).sujet("Old").build();
        when(projetService.getProjetById(2L)).thenReturn(existing);
        when(projetService.updateProjet(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("CD", c.updateProjet(new ProjetDto(2L, "CD")).getSujet());

        when(projetService.getAllProjets()).thenReturn(List.of(existing));
        assertEquals(1, c.getAllProjets().size());
        assertSame(existing, c.getProjetById(2L));
        c.deleteProjet(2L);
        verify(projetService).deleteProjet(2L);
    }

    @Test
    void equipeController_addAndUpdateWithEntreprise() {
        EquipeController c = new EquipeController(equipeService);
        Equipe saved = Equipe.builder().id(5L).nom("Alpha").build();
        when(equipeService.addEquipe(any())).thenReturn(saved);
        assertSame(saved, c.addEquipe(new EquipeDto(null, "Alpha", "Java", null)));

        Equipe linked = Equipe.builder().id(5L).nom("Alpha").entreprise(Entreprise.builder().id(9L).build()).build();
        when(equipeService.getEquipeById(5L)).thenReturn(saved);
        when(equipeService.updateEquipe(any())).thenReturn(saved);
        when(equipeService.assignEquipeToEntreprise(5L, 9L)).thenReturn(linked);
        assertEquals(9L, c.updateEquipe(new EquipeDto(5L, "Alpha", "DevOps", new RefDto(9L, null))).getEntreprise().getId());
        assertEquals("DevOps", saved.getSpecialite());
    }

    @Test
    void projetDetailleController_addAndUpdate() {
        ProjetDetailleController c = new ProjetDetailleController(projetDetailleService);
        ProjetDetaille saved = ProjetDetaille.builder().id(3L).technologie("Spring").build();
        when(projetDetailleService.addProjetDetaille(any())).thenReturn(saved);
        ProjetDetailleDto dto = new ProjetDetailleDto(null, "desc", "Spring", 100.0, LocalDate.of(2026, 12, 10), null);
        assertSame(saved, c.addProjetDetaille(dto));

        when(projetDetailleService.getProjetDetailleById(3L)).thenReturn(saved);
        when(projetDetailleService.updateProjetDetaille(any())).thenReturn(saved);
        when(projetDetailleService.assignProjetDetailleToProjet(3L, 4L)).thenReturn(saved);
        ProjetDetailleDto upd = new ProjetDetailleDto(3L, "d2", "Angular", 200.0, LocalDate.of(2026, 12, 11), new RefDto(4L, null));
        assertSame(saved, c.updateProjetDetaille(upd));
        assertEquals("Angular", saved.getTechnologie());
        verify(projetDetailleService).assignProjetDetailleToProjet(3L, 4L);
    }
}
