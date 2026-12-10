package tn.esprit.backend.dto;

/** Reference to another resource, only its id is used (e.g. {"id": 3}). */
public record RefDto(Long id, String nom) {
}
