package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.OperationRefuseeException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.NbVehiculesAgenceDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponseDTO;
import tn.esprit.autoloc.web.dto.VehiculeResumeDTO;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IAgenceRepository agenceRepository;
    private final VehiculeMapper vehiculeMapper;

    // ===================== CRUD en DTO =====================

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO findById(Long id) {
        // J7 : agence + équipements chargés en une seule requête (plus de requêtes lazy supplémentaires)
        Vehicule vehicule = vehiculeRepository.findByIdAvecEquipements(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    public VehiculeResponseDTO create(VehiculeRequestDTO dto) {
        // K6 : immatriculation unique
        if (vehiculeRepository.existsByImmatriculation(dto.immatriculation())) {
            throw new OperationRefuseeException(
                    "L'immatriculation " + dto.immatriculation() + " est déjà utilisée");
        }
        // 1. DTO -> entité (statut DISPONIBLE, id/agence/collections ignorés)
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        // 2. Agence résolue par le service + synchronisation des deux côtés (Atelier 8)
        Agence agence = chargerAgence(dto.agenceId());
        agence.addVehicule(vehicule);
        // 3. Enregistrement puis DTO de réponse
        return vehiculeMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    public Vehicule update(Long id, Vehicule vehicule) {
        Vehicule existant = chargerVehicule(id);
        existant.setImmatriculation(vehicule.getImmatriculation());
        existant.setMarque(vehicule.getMarque());
        existant.setModele(vehicule.getModele());
        existant.setCategorie(vehicule.getCategorie());
        existant.setTarifJournalier(vehicule.getTarifJournalier());
        existant.setStatut(vehicule.getStatut());
        return existant;
    }

    @Override
    public void delete(Long id) {
        Vehicule vehicule = chargerVehicule(id);
        if (vehicule.getAgence() != null) {
            vehicule.getAgence().removeVehicule(vehicule);
        }
        vehiculeRepository.delete(vehicule);
    }

    // ===================== Associations =====================

    @Override
    public VehiculeResponseDTO affecterEquipement(Long vehiculeId, Long equipementId) {
        Vehicule vehicule = chargerVehicule(vehiculeId);
        Equipement equipement = chargerEquipement(equipementId);
        if (vehicule.getEquipements().contains(equipement)) {
            throw new OperationRefuseeException(
                    "L'équipement " + equipementId + " est déjà affecté au véhicule " + vehiculeId);
        }
        vehicule.addEquipement(equipement);
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    public VehiculeResponseDTO desaffecterEquipement(Long vehiculeId, Long equipementId) {
        Vehicule vehicule = chargerVehicule(vehiculeId);
        Equipement equipement = chargerEquipement(equipementId);
        if (!vehicule.getEquipements().contains(equipement)) {
            throw new OperationRefuseeException(
                    "L'équipement " + equipementId + " n'est pas affecté au véhicule " + vehiculeId);
        }
        vehicule.removeEquipement(equipement);
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipement> findEquipements(Long vehiculeId) {
        return List.copyOf(chargerVehicule(vehiculeId).getEquipements());
    }

    @Override
    public VehiculeResponseDTO retirerAgence(Long vehiculeId) {
        Vehicule vehicule = chargerVehicule(vehiculeId);
        Agence agence = vehicule.getAgence();
        if (agence == null) {
            throw new OperationRefuseeException("Le véhicule " + vehiculeId + " n'est affecté à aucune agence");
        }
        agence.removeVehicule(vehicule);
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> getVehiculesCategorieAndTarifJournalierBetween(CategorieVehicule categorie, BigDecimal min, BigDecimal max) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByCategorieAndTarifJournalierBetween(categorie, min, max));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> getVehiculeParMail(String email) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findVehiculesByClientEmail(email));
    }

    // ===================== Étape 6 — Keywords =====================

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByMarque(String marque) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByMarque(marque));
    }

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategorieEtStatut(CategorieVehicule categorie, StatutVehicule statut) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByCategorieAndStatut(categorie, statut));
    }

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByTarifEntre(BigDecimal min, BigDecimal max) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByTarifJournalierBetweenOrderByTarifJournalierAsc(min, max));
    }

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByModeleContenant(String motCle) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByModeleContainingIgnoreCase(motCle));
    }

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategories(List<CategorieVehicule> categories) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByCategorieIn(categories));
    }

    @Override @Transactional(readOnly = true)
    public boolean existeImmatriculation(String immatriculation) {
        return vehiculeRepository.existsByImmatriculation(immatriculation);
    }

    @Override @Transactional(readOnly = true)
    public long compterParStatut(StatutVehicule statut) {
        return vehiculeRepository.countByStatut(statut);
    }

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findTop3MoinsChers() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findTop3ByOrderByTarifJournalierAsc());
    }

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByAgence(Long agenceId) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByAgenceIdAgence(agenceId));
    }

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findSansAgence() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByAgenceIsNull());
    }

    // ===================== Étape 7 — Jointures =====================

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByVilleAgence(String ville) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByVilleAgence(ville));
    }

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByEquipement(String libelle) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByEquipement(libelle));
    }

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(long n) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findAvecAuMoinsNEquipements(n));
    }

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findReservesParClient(Long clientId) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findReservesParClient(clientId));
    }

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findJamaisReserves() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findJamaisReserves());
    }

    @Override @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findEnMaintenanceLe(LocalDate date) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findEnMaintenanceLe(date));
    }

    @Override @Transactional(readOnly = true)
    public VehiculeResponseDTO findByIdAvecEquipements(Long id) {
        return findById(id);
    }

    @Override @Transactional(readOnly = true)
    public List<NbVehiculesAgenceDTO> compterParAgence() {
        return vehiculeRepository.compterParAgence();
    }

    // ===================== Utilitaires =====================

    private Vehicule chargerVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private Agence chargerAgence(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    private Equipement chargerEquipement(Long id) {
        return equipementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", id));
    }
}
