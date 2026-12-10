package tn.esprit.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IEntrepriseService;
import tn.esprit.backend.service.IEquipeService;
import tn.esprit.backend.service.IProjetService;

import static org.junit.jupiter.api.Assertions.*;

/** Integration test against an in-memory H2 database (see src/test/resources). */
@SpringBootTest
@Transactional
class GestionProjetsIntegrationTest {

    @Autowired
    IEntrepriseService entrepriseService;
    @Autowired
    IEquipeService equipeService;
    @Autowired
    IProjetService projetService;

    @Test
    void createEntrepriseEquipeProjet_andAssign() {
        Entreprise ent = entrepriseService.addEntreprise(Entreprise.builder().nom("ESPRIT").adresse("Ariana").build());
        Equipe eq = equipeService.addEquipe(Equipe.builder().nom("DevOps Team").specialite("CI/CD").build());
        Projet pr = projetService.addProjet(Projet.builder().sujet("Pipeline Jenkins").build());

        Equipe assigned = equipeService.assignEquipeToEntreprise(eq.getId(), ent.getId());
        assertEquals("ESPRIT", assigned.getEntreprise().getNom());

        equipeService.assignEquipeToProjet(eq.getId(), pr.getId());
        assertEquals(1, equipeService.getEquipesByEntreprise(ent.getId()).size());
        assertFalse(projetService.getAllProjets().isEmpty());
    }
}
