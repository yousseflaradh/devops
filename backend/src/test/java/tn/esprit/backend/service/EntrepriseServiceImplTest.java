package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl entrepriseService;

    @Test
    void addEntreprise_savesEntreprise() {
        Entreprise e = Entreprise.builder().nom("ESPRIT").adresse("Ariana").build();
        when(entrepriseRepository.save(e)).thenReturn(e);
        assertEquals("ESPRIT", entrepriseService.addEntreprise(e).getNom());
    }

    @Test
    void updateEntreprise_savesEntreprise() {
        Entreprise e = Entreprise.builder().id(1L).nom("ESPRIT").build();
        when(entrepriseRepository.save(e)).thenReturn(e);
        assertSame(e, entrepriseService.updateEntreprise(e));
    }

    @Test
    void getEntrepriseById_foundAndMissing() {
        Entreprise e = Entreprise.builder().id(1L).nom("A").build();
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(e));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.empty());
        assertEquals("A", entrepriseService.getEntrepriseById(1L).getNom());
        assertNull(entrepriseService.getEntrepriseById(2L));
    }

    @Test
    void getAllEntreprises_returnsList() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(new Entreprise()));
        assertEquals(1, entrepriseService.getAllEntreprises().size());
    }

    @Test
    void deleteEntreprise_callsRepository() {
        entrepriseService.deleteEntreprise(5L);
        verify(entrepriseRepository).deleteById(5L);
    }
}
