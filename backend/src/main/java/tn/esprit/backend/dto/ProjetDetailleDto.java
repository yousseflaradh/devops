package tn.esprit.backend.dto;

import tn.esprit.backend.entity.ProjetDetaille;

import java.time.LocalDate;

/** Request body for ProjetDetaille; the optional projet reference is resolved by the service. */
public record ProjetDetailleDto(Long id, String description, String technologie,
                                Double coutProvisoire, LocalDate dateDebut, RefDto projet) {

    public ProjetDetaille toEntity() {
        return ProjetDetaille.builder().id(id).description(description).technologie(technologie)
                .coutProvisoire(coutProvisoire).dateDebut(dateDebut).build();
    }

    public void applyTo(ProjetDetaille pd) {
        pd.setDescription(description);
        pd.setTechnologie(technologie);
        pd.setCoutProvisoire(coutProvisoire);
        pd.setDateDebut(dateDebut);
    }

    public Long projetId() {
        return projet == null ? null : projet.id();
    }
}
