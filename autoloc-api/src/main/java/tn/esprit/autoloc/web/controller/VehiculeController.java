package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.NbVehiculesAgenceDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponseDTO;
import tn.esprit.autoloc.web.dto.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules", description = "DTO, validation, recherches Keywords et jointures JPQL")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    // ===================== CRUD =====================

    @GetMapping
    @Operation(summary = "Lister les véhicules (format résumé)")
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lire un véhicule (agence + libellés des équipements)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    public VehiculeResponseDTO findById(@PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Créer un véhicule (données validées)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Véhicule créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable"),
            @ApiResponse(responseCode = "409", description = "Immatriculation déjà utilisée")})
    public ResponseEntity<VehiculeResponseDTO> create(@Valid @RequestBody VehiculeRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier les champs d'un véhicule")
    public Vehicule update(@PathVariable Long id, @RequestBody Vehicule vehicule) {
        return vehiculeService.update(id, vehicule);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un véhicule")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vehiculeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===================== Associations =====================

    @PostMapping("/{id}/equipements/{equipementId}")
    @Operation(summary = "Affecter un équipement à un véhicule")
    public VehiculeResponseDTO affecterEquipement(@PathVariable Long id, @PathVariable Long equipementId) {
        return vehiculeService.affecterEquipement(id, equipementId);
    }

    @PutMapping("/{id}/equipements/{equipementId}/retirer")
    @Operation(summary = "Retirer un équipement d'un véhicule")
    public VehiculeResponseDTO retirerEquipement(@PathVariable Long id, @PathVariable Long equipementId) {
        return vehiculeService.desaffecterEquipement(id, equipementId);
    }

    @GetMapping("/{id}/equipements")
    @Operation(summary = "Lister les équipements d'un véhicule")
    public List<Equipement> findEquipements(@PathVariable Long id) {
        return vehiculeService.findEquipements(id);
    }

    @PutMapping("/{id}/agence")
    @Operation(summary = "Retirer l'agence d'un véhicule")
    public VehiculeResponseDTO retirerAgence(@PathVariable Long id) {
        return vehiculeService.retirerAgence(id);
    }

    @GetMapping("/getCategorieTarif/{categorie}/{min}/{max}")
    @Operation(summary = "Véhicules d'une catégorie dans une fourchette de tarif")
    public List<VehiculeResumeDTO> getCategorieTarif(@PathVariable CategorieVehicule categorie,
                                                     @PathVariable BigDecimal min, @PathVariable BigDecimal max) {
        return vehiculeService.getVehiculesCategorieAndTarifJournalierBetween(categorie, min, max);
    }

    @GetMapping("/getvehEmail/{email}")
    @Operation(summary = "Véhicules réservés par un client (email)")
    public List<VehiculeResumeDTO> getVehiculeEmail(@PathVariable String email) {
        return vehiculeService.getVehiculeParMail(email);
    }

    // ===================== Étape 6 — Keywords =====================

    @GetMapping("/recherche/marque/{marque}")
    @Operation(summary = "K1 — véhicules d'une marque")
    public List<VehiculeResumeDTO> findByMarque(@PathVariable String marque) {
        return vehiculeService.findByMarque(marque);
    }

    @GetMapping("/recherche/categorie/{categorie}/statut/{statut}")
    @Operation(summary = "K2 — véhicules d'une catégorie et d'un statut")
    public List<VehiculeResumeDTO> findByCategorieEtStatut(@PathVariable CategorieVehicule categorie,
                                                           @PathVariable StatutVehicule statut) {
        return vehiculeService.findByCategorieEtStatut(categorie, statut);
    }

    @GetMapping("/recherche/tarif/{min}/{max}")
    @Operation(summary = "K3 — tarif entre min et max, tri croissant")
    public List<VehiculeResumeDTO> findByTarif(@PathVariable BigDecimal min, @PathVariable BigDecimal max) {
        return vehiculeService.findByTarifEntre(min, max);
    }

    @GetMapping("/recherche/modele/{motCle}")
    @Operation(summary = "K4 — modèle contenant un mot-clé (insensible à la casse)")
    public List<VehiculeResumeDTO> findByModele(@PathVariable String motCle) {
        return vehiculeService.findByModeleContenant(motCle);
    }

    @GetMapping("/recherche/categories/{categories}")
    @Operation(summary = "K5 — véhicules d'une liste de catégories (ex. SUV,BERLINE)")
    public List<VehiculeResumeDTO> findByCategories(@PathVariable List<CategorieVehicule> categories) {
        return vehiculeService.findByCategories(categories);
    }

    @GetMapping("/recherche/existe/{immatriculation}")
    @Operation(summary = "K6 — l'immatriculation existe-t-elle ?")
    public boolean existeImmatriculation(@PathVariable String immatriculation) {
        return vehiculeService.existeImmatriculation(immatriculation);
    }

    @GetMapping("/recherche/compter/{statut}")
    @Operation(summary = "K7 — nombre de véhicules dans un statut")
    public long compterParStatut(@PathVariable StatutVehicule statut) {
        return vehiculeService.compterParStatut(statut);
    }

    @GetMapping("/recherche/top3-moins-chers")
    @Operation(summary = "K8 — les 3 véhicules les moins chers")
    public List<VehiculeResumeDTO> findTop3MoinsChers() {
        return vehiculeService.findTop3MoinsChers();
    }

    @GetMapping("/recherche/agence/{agenceId}")
    @Operation(summary = "K9 — véhicules d'une agence")
    public List<VehiculeResumeDTO> findByAgence(@PathVariable Long agenceId) {
        return vehiculeService.findByAgence(agenceId);
    }

    @GetMapping("/recherche/sans-agence")
    @Operation(summary = "K10 — véhicules sans agence")
    public List<VehiculeResumeDTO> findSansAgence() {
        return vehiculeService.findSansAgence();
    }

    // ===================== Étape 7 — Jointures =====================

    @GetMapping("/ville/{ville}")
    @Operation(summary = "J1 — véhicules des agences d'une ville")
    public List<VehiculeResumeDTO> findByVille(@PathVariable String ville) {
        return vehiculeService.findByVilleAgence(ville);
    }

    @GetMapping("/equipement/{libelle}")
    @Operation(summary = "J2 — véhicules possédant un équipement")
    public List<VehiculeResumeDTO> findByEquipement(@PathVariable String libelle) {
        return vehiculeService.findByEquipement(libelle);
    }

    @GetMapping("/equipements/min/{n}")
    @Operation(summary = "J3 — véhicules possédant au moins N équipements")
    public List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(@PathVariable long n) {
        return vehiculeService.findAvecAuMoinsNEquipements(n);
    }

    @GetMapping("/client/{clientId}")
    @Operation(summary = "J4 — véhicules déjà réservés par un client")
    public List<VehiculeResumeDTO> findReservesParClient(@PathVariable Long clientId) {
        return vehiculeService.findReservesParClient(clientId);
    }

    @GetMapping("/jamais-reserves")
    @Operation(summary = "J5 — véhicules jamais réservés")
    public List<VehiculeResumeDTO> findJamaisReserves() {
        return vehiculeService.findJamaisReserves();
    }

    @GetMapping("/maintenance/{date}")
    @Operation(summary = "J6 — véhicules en maintenance à une date (yyyy-MM-dd)")
    public List<VehiculeResumeDTO> findEnMaintenanceLe(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return vehiculeService.findEnMaintenanceLe(date);
    }

    @GetMapping("/{id}/complet")
    @Operation(summary = "J7 — véhicule + agence + équipements en une seule requête (JOIN FETCH)")
    public VehiculeResponseDTO findByIdAvecEquipements(@PathVariable Long id) {
        return vehiculeService.findByIdAvecEquipements(id);
    }

    @GetMapping("/stats/par-agence")
    @Operation(summary = "J8 — nombre de véhicules par agence")
    public List<NbVehiculesAgenceDTO> compterParAgence() {
        return vehiculeService.compterParAgence();
    }
}
