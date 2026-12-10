package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl projetService;

    @Test
    void addProjet_savesAndReturnsProjet() {
        Projet p = Projet.builder().sujet("DevOps").build();
        when(projetRepository.save(p)).thenReturn(p);
        assertEquals("DevOps", projetService.addProjet(p).getSujet());
        verify(projetRepository).save(p);
    }

    @Test
    void updateProjet_savesProjet() {
        Projet p = Projet.builder().id(1L).sujet("Maj").build();
        when(projetRepository.save(p)).thenReturn(p);
        assertEquals(1L, projetService.updateProjet(p).getId());
    }

    @Test
    void getProjetById_returnsNullWhenMissing() {
        when(projetRepository.findById(9L)).thenReturn(Optional.empty());
        assertNull(projetService.getProjetById(9L));
    }

    @Test
    void getProjetById_returnsProjet() {
        Projet p = Projet.builder().id(2L).sujet("CI/CD").build();
        when(projetRepository.findById(2L)).thenReturn(Optional.of(p));
        assertEquals("CI/CD", projetService.getProjetById(2L).getSujet());
    }

    @Test
    void getAllProjets_returnsList() {
        when(projetRepository.findAll()).thenReturn(List.of(new Projet(), new Projet()));
        assertEquals(2, projetService.getAllProjets().size());
    }

    @Test
    void deleteProjet_callsRepository() {
        projetService.deleteProjet(3L);
        verify(projetRepository).deleteById(3L);
    }
}
