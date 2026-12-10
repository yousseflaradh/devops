package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Projet;

/** Request body for Projet. */
public record ProjetDto(Long id, String sujet) {

    public Projet toEntity() {
        return Projet.builder().id(id).sujet(sujet).build();
    }

    public void applyTo(Projet p) {
        p.setSujet(sujet);
    }
}
