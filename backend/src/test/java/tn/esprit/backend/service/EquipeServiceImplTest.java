package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;
    @Mock
    EntrepriseRepository entrepriseRepository;
    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl equipeService;

    @Test
    void crudOperations_delegateToRepository() {
        Equipe e = Equipe.builder().id(1L).nom("Alpha").specialite("Java").build();
        when(equipeRepository.save(e)).thenReturn(e);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));
        when(equipeRepository.findAll()).thenReturn(List.of(e));

        assertEquals("Alpha", equipeService.addEquipe(e).getNom());
        assertEquals("Alpha", equipeService.updateEquipe(e).getNom());
        assertEquals("Java", equipeService.getEquipeById(1L).getSpecialite());
        assertEquals(1, equipeService.getAllEquipes().size());
        equipeService.deleteEquipe(1L);
        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void getEquipesByEntreprise_delegates() {
        when(equipeRepository.findByEntrepriseId(7L)).thenReturn(List.of(new Equipe(), new Equipe()));
        assertEquals(2, equipeService.getEquipesByEntreprise(7L).size());
    }

    @Test
    void assignEquipeToEntreprise_setsEntreprise() {
        Equipe e = Equipe.builder().id(1L).build();
        Entreprise ent = Entreprise.builder().id(2L).nom("ESPRIT").build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(ent));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(i -> i.getArgument(0));

        assertEquals("ESPRIT", equipeService.assignEquipeToEntreprise(1L, 2L).getEntreprise().getNom());
    }

    @Test
    void assignEquipeToEntreprise_throwsWhenEquipeMissing() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> equipeService.assignEquipeToEntreprise(1L, 2L));
    }

    @Test
    void assignEquipeToProjet_addsProjet() {
        Equipe e = Equipe.builder().id(1L).build();
        Projet p = Projet.builder().id(3L).sujet("DevOps").build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(p));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(i -> i.getArgument(0));

        assertTrue(equipeService.assignEquipeToProjet(1L, 3L).getProjets().contains(p));
    }

    @Test
    void assignEquipeToProjet_throwsWhenProjetMissing() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(new Equipe()));
        when(projetRepository.findById(3L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> equipeService.assignEquipeToProjet(1L, 3L));
    }
}
