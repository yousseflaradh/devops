package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;
    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl service;

    @Test
    void crudOperations_delegateToRepository() {
        ProjetDetaille pd = ProjetDetaille.builder().id(1L).technologie("Spring")
                .coutProvisoire(1500.0).dateDebut(LocalDate.of(2026, 12, 1)).build();
        when(projetDetailleRepository.save(pd)).thenReturn(pd);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd));
        when(projetDetailleRepository.findAll()).thenReturn(List.of(pd));

        assertEquals("Spring", service.addProjetDetaille(pd).getTechnologie());
        assertEquals(1500.0, service.updateProjetDetaille(pd).getCoutProvisoire());
        assertNotNull(service.getProjetDetailleById(1L));
        assertEquals(1, service.getAllProjetsDetailles().size());
        service.deleteProjetDetaille(1L);
        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void getProjetDetaillesByProjet_delegates() {
        when(projetDetailleRepository.findByProjetId(4L)).thenReturn(List.of(new ProjetDetaille()));
        assertEquals(1, service.getProjetDetaillesByProjet(4L).size());
    }

    @Test
    void assignProjetDetailleToProjet_setsProjet() {
        ProjetDetaille pd = ProjetDetaille.builder().id(1L).build();
        Projet p = Projet.builder().id(2L).sujet("DevOps").build();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd));
        when(projetRepository.findById(2L)).thenReturn(Optional.of(p));
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).thenAnswer(i -> i.getArgument(0));

        assertEquals("DevOps", service.assignProjetDetailleToProjet(1L, 2L).getProjet().getSujet());
    }

    @Test
    void assignProjetDetailleToProjet_throwsWhenMissing() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.assignProjetDetailleToProjet(1L, 2L));
    }
}
