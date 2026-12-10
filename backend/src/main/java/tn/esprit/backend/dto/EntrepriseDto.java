package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;

/** Request body for Entreprise (avoids binding HTTP input directly to a JPA entity). */
public record EntrepriseDto(Long id, String nom, String adresse) {

    public Entreprise toEntity() {
        return Entreprise.builder().id(id).nom(nom).adresse(adresse).build();
    }

    public void applyTo(Entreprise e) {
        e.setNom(nom);
        e.setAdresse(adresse);
    }
}
