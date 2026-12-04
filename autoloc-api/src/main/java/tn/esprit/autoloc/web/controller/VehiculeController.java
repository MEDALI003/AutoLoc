package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules", description = "CRUD des véhicules et affectation des équipements (ManyToMany)")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @GetMapping
    @Operation(summary = "Lister les véhicules")
    public List<Vehicule> findAll() {
        return vehiculeService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lire un véhicule (avec ses équipements)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    public Vehicule findById(@PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un véhicule")
    public Vehicule create(@RequestBody Vehicule vehicule) {
        return vehiculeService.create(vehicule);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier les champs d'un véhicule (les liens sont conservés)")
    public Vehicule update(@PathVariable Long id, @RequestBody Vehicule vehicule) {
        return vehiculeService.update(id, vehicule);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Véhicule supprimé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    public void delete(@PathVariable Long id) {
        vehiculeService.delete(id);
    }

    @PostMapping("/{id}/equipements/{equipementId}")
    @Operation(summary = "Affecter un équipement à un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Équipement affecté ; renvoie le véhicule"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable"),
            @ApiResponse(responseCode = "409", description = "Équipement déjà affecté à ce véhicule")})
    public Vehicule affecterEquipement(@PathVariable Long id, @PathVariable Long equipementId) {
        return vehiculeService.affecterEquipement(id, equipementId);
    }



    @GetMapping("/{id}/equipements")
    @Operation(summary = "Lister les équipements d'un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des équipements"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    public List<Equipement> findEquipements(@PathVariable Long id) {
        return vehiculeService.findEquipements(id);
    }
    @PutMapping("/{id}/agence")
    @Operation(summary = "Mettre à jour le véhicule : retirer son agence (agence_id = NULL)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule mis à jour, agence = null"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable"),
            @ApiResponse(responseCode = "409", description = "Le véhicule n'a pas d'agence")})
    public Vehicule retirerAgence(@PathVariable Long id) {
        return vehiculeService.retirerAgence(id);
    }
    @PutMapping("/{id}/equipements/{equipementId}/retirer")
    @Operation(summary = "Mettre à jour le véhicule : retirer un équipement (l'équipement est conservé)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule mis à jour sans l'équipement"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable"),
            @ApiResponse(responseCode = "409", description = "Équipement non affecté à ce véhicule")})
    public Vehicule retirerEquipement(@PathVariable Long id, @PathVariable Long equipementId) {
        return vehiculeService.desaffecterEquipement(id, equipementId);
    }
    @PostMapping("/addVehiculeAndAssignToAgence/{idAgence}")
    Vehicule addVehiculeAndAssignToAgence(@RequestBody Vehicule vehicule,@PathVariable Long idAgence) {
        return vehiculeService.addVehiculeAndAssignToAgence(vehicule,idAgence);
    }
    @GetMapping("/getDto/{idVehicule}")
    VehiculeDTO getVehiculeDTO(@PathVariable Long idVehicule) {
        return vehiculeService.getVehiculeDTO(idVehicule);
    }
    @GetMapping("/getVehiculeCategorie/{categorie}")
    List<Vehicule> getVehiculeCategorie(@PathVariable CategorieVehicule categorie) {
        return vehiculeService.getVehiculesCategorie(categorie);
    }
    @GetMapping("/getCategorieTarif/{categorie}/{min}/{max}")
    List<Vehicule>getCategorieTarif(@PathVariable CategorieVehicule categorie, @PathVariable BigDecimal min, @PathVariable BigDecimal max) {
        return vehiculeService.getVehiculesCategorieAndTarifJournalierBetween(categorie, min, max);
    }
}
