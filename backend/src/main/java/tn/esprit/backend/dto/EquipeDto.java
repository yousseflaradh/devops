package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Equipe;

/** Request body for Equipe; the optional entreprise reference is resolved by the service. */
public record EquipeDto(Long id, String nom, String specialite, RefDto entreprise) {

    public Equipe toEntity() {
        return Equipe.builder().id(id).nom(nom).specialite(specialite).build();
    }

    public void applyTo(Equipe e) {
        e.setNom(nom);
        e.setSpecialite(specialite);
    }

    public Long entrepriseId() {
        return entreprise == null ? null : entreprise.id();
    }
}
