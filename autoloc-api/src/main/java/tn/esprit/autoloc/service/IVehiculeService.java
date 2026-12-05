package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.NbVehiculesAgenceDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponseDTO;
import tn.esprit.autoloc.web.dto.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IVehiculeService {

    // ===== CRUD en DTO =====
    List<VehiculeResumeDTO> findAll();

    VehiculeResponseDTO findById(Long id);

    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    Vehicule update(Long id, Vehicule vehicule);

    void delete(Long id);

    // ===== Associations (ateliers précédents) =====
    VehiculeResponseDTO affecterEquipement(Long vehiculeId, Long equipementId);

    VehiculeResponseDTO desaffecterEquipement(Long vehiculeId, Long equipementId);

    List<Equipement> findEquipements(Long vehiculeId);

    VehiculeResponseDTO retirerAgence(Long vehiculeId);

    List<VehiculeResumeDTO> getVehiculesCategorieAndTarifJournalierBetween(CategorieVehicule categorie, BigDecimal min, BigDecimal max);

    List<VehiculeResumeDTO> getVehiculeParMail(String email);

    // ===== Étape 6 — Keywords =====
    List<VehiculeResumeDTO> findByMarque(String marque);                                      // K1
    List<VehiculeResumeDTO> findByCategorieEtStatut(CategorieVehicule c, StatutVehicule s);   // K2
    List<VehiculeResumeDTO> findByTarifEntre(BigDecimal min, BigDecimal max);                 // K3
    List<VehiculeResumeDTO> findByModeleContenant(String motCle);                             // K4
    List<VehiculeResumeDTO> findByCategories(List<CategorieVehicule> categories);             // K5
    boolean existeImmatriculation(String immatriculation);                                    // K6
    long compterParStatut(StatutVehicule statut);                                             // K7
    List<VehiculeResumeDTO> findTop3MoinsChers();                                             // K8
    List<VehiculeResumeDTO> findByAgence(Long agenceId);                                      // K9
    List<VehiculeResumeDTO> findSansAgence();                                                 // K10

    // ===== Étape 7 — Jointures =====
    List<VehiculeResumeDTO> findByVilleAgence(String ville);                  // J1
    List<VehiculeResumeDTO> findByEquipement(String libelle);                 // J2
    List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(long n);              // J3
    List<VehiculeResumeDTO> findReservesParClient(Long clientId);             // J4
    List<VehiculeResumeDTO> findJamaisReserves();                             // J5
    List<VehiculeResumeDTO> findEnMaintenanceLe(LocalDate date);              // J6
    VehiculeResponseDTO findByIdAvecEquipements(Long id);                     // J7
    List<NbVehiculesAgenceDTO> compterParAgence();                            // J8
}
