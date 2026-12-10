package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.ProjetDetailleDto;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

@RestController
@RequestMapping("/projet-detaille")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ProjetDetailleController {

    IProjetDetailleService projetDetailleService;

    @PostMapping("/add")
    public ProjetDetaille addProjetDetaille(@RequestBody ProjetDetailleDto dto) {
        ProjetDetaille saved = projetDetailleService.addProjetDetaille(dto.toEntity());
        return linkProjet(saved, dto);
    }

    @PutMapping("/update")
    public ProjetDetaille updateProjetDetaille(@RequestBody ProjetDetailleDto dto) {
        ProjetDetaille existing = dto.id() == null ? null : projetDetailleService.getProjetDetailleById(dto.id());
        ProjetDetaille saved;
        if (existing == null) {
            saved = projetDetailleService.updateProjetDetaille(dto.toEntity());
        } else {
            dto.applyTo(existing);
            saved = projetDetailleService.updateProjetDetaille(existing);
        }
        return linkProjet(saved, dto);
    }

    private ProjetDetaille linkProjet(ProjetDetaille saved, ProjetDetailleDto dto) {
        Long projetId = dto.projetId();
        if (projetId == null) {
            return saved;
        }
        return projetDetailleService.assignProjetDetailleToProjet(saved.getId(), projetId);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjetDetaille(@PathVariable Long id) {
        projetDetailleService.deleteProjetDetaille(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDetaille getProjetDetailleById(@PathVariable Long id) {
        return projetDetailleService.getProjetDetailleById(id);
    }

    @GetMapping("/all")
    public List<ProjetDetaille> getAllProjetsDetailles() {
        return projetDetailleService.getAllProjetsDetailles();
    }

    @GetMapping("/by-projet/{projetId}")
    public List<ProjetDetaille> getProjetDetaillesByProjet(@PathVariable Long projetId) {
        return projetDetailleService.getProjetDetaillesByProjet(projetId);
    }

    @PutMapping("/assign-projet/{projetDetailleId}/{projetId}")
    public ProjetDetaille assignProjetDetailleToProjet(@PathVariable Long projetDetailleId, @PathVariable Long projetId) {
        return projetDetailleService.assignProjetDetailleToProjet(projetDetailleId, projetId);
    }
}
