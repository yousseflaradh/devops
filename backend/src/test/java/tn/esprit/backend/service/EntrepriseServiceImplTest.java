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
    EntrepriseServiceImpl service;

    private Entreprise entreprise(Long id, String nom) {
        Entreprise e = new Entreprise();
        e.setId(id);
        e.setNom(nom);
        e.setAdresse("Tunis");
        return e;
    }

    @Test
    void addEntreprise_saves() {
        Entreprise e = entreprise(null, "ESPRIT");
        when(entrepriseRepository.save(e)).thenReturn(entreprise(1L, "ESPRIT"));
        assertEquals(1L, service.addEntreprise(e).getId());
        verify(entrepriseRepository).save(e);
    }

    @Test
    void getById_found_and_notFound() {
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise(1L, "ESPRIT")));
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());
        assertEquals("ESPRIT", service.getEntrepriseById(1L).getNom());
        assertNull(service.getEntrepriseById(99L));
    }

    @Test
    void getAll_returnsList() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(entreprise(1L, "A"), entreprise(2L, "B")));
        assertEquals(2, service.getAllEntreprises().size());
    }

    @Test
    void update_and_delete() {
        Entreprise e = entreprise(1L, "New");
        when(entrepriseRepository.save(e)).thenReturn(e);
        assertEquals("New", service.updateEntreprise(e).getNom());
        service.deleteEntreprise(1L);
        verify(entrepriseRepository).deleteById(1L);
    }
}