package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.EquipeDto;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

@RestController
@RequestMapping("/equipe")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class EquipeController {

    IEquipeService equipeService;

    @PostMapping("/add")
    public Equipe addEquipe(@RequestBody EquipeDto dto) {
        Equipe saved = equipeService.addEquipe(dto.toEntity());
        return linkEntreprise(saved, dto);
    }

    @PutMapping("/update")
    public Equipe updateEquipe(@RequestBody EquipeDto dto) {
        Equipe existing = dto.id() == null ? null : equipeService.getEquipeById(dto.id());
        Equipe saved;
        if (existing == null) {
            saved = equipeService.updateEquipe(dto.toEntity());
        } else {
            dto.applyTo(existing);
            saved = equipeService.updateEquipe(existing);
        }
        return linkEntreprise(saved, dto);
    }

    private Equipe linkEntreprise(Equipe saved, EquipeDto dto) {
        Long entrepriseId = dto.entrepriseId();
        if (entrepriseId == null) {
            return saved;
        }
        return equipeService.assignEquipeToEntreprise(saved.getId(), entrepriseId);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
    }

    @GetMapping("/get/{id}")
    public Equipe getEquipeById(@PathVariable Long id) {
        return equipeService.getEquipeById(id);
    }

    @GetMapping("/all")
    public List<Equipe> getAllEquipes() {
        return equipeService.getAllEquipes();
    }

    @GetMapping("/by-entreprise/{entrepriseId}")
    public List<Equipe> getEquipesByEntreprise(@PathVariable Long entrepriseId) {
        return equipeService.getEquipesByEntreprise(entrepriseId);
    }

    @PutMapping("/assign-entreprise/{equipeId}/{entrepriseId}")
    public Equipe assignEquipeToEntreprise(@PathVariable Long equipeId, @PathVariable Long entrepriseId) {
        return equipeService.assignEquipeToEntreprise(equipeId, entrepriseId);
    }

    @PutMapping("/assign-projet/{equipeId}/{projetId}")
    public Equipe assignEquipeToProjet(@PathVariable Long equipeId, @PathVariable Long projetId) {
        return equipeService.assignEquipeToProjet(equipeId, projetId);
    }
}
