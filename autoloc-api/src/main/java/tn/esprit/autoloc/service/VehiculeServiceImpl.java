package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.OperationRefuseeException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IAgenceRepository iAgenceRepository;
    private final VehiculeMapper vehiculeMapper;
    // ✅ removed: private final IVehiculeService iVehiculeService;  (caused the circular dependency)

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findAll() {
        return vehiculeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Vehicule findById(Long id) {
        return chargerVehicule(id);
    }

    @Override
    public Vehicule create(Vehicule vehicule) {
        vehicule.setIdVehicule(null);
        vehicule.setEquipements(new HashSet<>());   // les affectations passent par affecterEquipement
        vehicule.setAgence(null);                   // et par IAgenceService
        return vehiculeRepository.save(vehicule);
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
        return existant;   // les équipements et l'agence ne sont pas écrasés
    }

    @Override
    public void delete(Long id) {
        Vehicule vehicule = chargerVehicule(id);
        if (vehicule.getAgence() != null) {
            vehicule.getAgence().removeVehicule(vehicule);
        }
        vehiculeRepository.delete(vehicule);   // les lignes vehicule_equipement suivent
    }

    @Override
    public Vehicule affecterEquipement(Long vehiculeId, Long equipementId) {
        Vehicule vehicule = chargerVehicule(vehiculeId);
        Equipement equipement = chargerEquipement(equipementId);
        if (vehicule.getEquipements().contains(equipement)) {
            throw new OperationRefuseeException(
                    "L'équipement " + equipementId + " est déjà affecté au véhicule " + vehiculeId);
        }
        vehicule.addEquipement(equipement);   // INSERT INTO vehicule_equipement au commit
        return vehicule;
    }

    @Override
    public Vehicule desaffecterEquipement(Long vehiculeId, Long equipementId) {
        Vehicule vehicule = chargerVehicule(vehiculeId);
        Equipement equipement = chargerEquipement(equipementId);
        if (!vehicule.getEquipements().contains(equipement)) {
            throw new OperationRefuseeException(
                    "L'équipement " + equipementId + " n'est pas affecté au véhicule " + vehiculeId);
        }
        vehicule.removeEquipement(equipement);   // DELETE FROM vehicule_equipement ; équipement conservé
        return vehicule;                         // renvoie le véhicule mis à jour
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipement> findEquipements(Long vehiculeId) {
        return List.copyOf(chargerVehicule(vehiculeId).getEquipements());
    }

    @Override
    public Vehicule retirerAgence(Long vehiculeId) {
        Vehicule vehicule = chargerVehicule(vehiculeId);
        Agence agence = vehicule.getAgence();
        if (agence == null) {
            throw new OperationRefuseeException("Le véhicule " + vehiculeId + " n'est affecté à aucune agence");
        }
        agence.removeVehicule(vehicule);   // synchronise les deux côtés → UPDATE agence_id = NULL au commit
        return vehicule;
    }

    @Override
    public Vehicule addVehiculeAndAssignToAgence(Vehicule vehicule, Long idAgence) {
        Agence newAgence = iAgenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence"));   // ✅ message corrigé
        vehicule.setAgence(newAgence);
        return vehiculeRepository.save(vehicule);
    }

    @Transactional(readOnly = true)
    public VehiculeDTO getVehiculeDTO(Long id) {
        return vehiculeMapper.toDto(chargerVehicule(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> getVehiculesCategorie(CategorieVehicule categorie) {
        return vehiculeRepository.findByCategorie(categorie);   // ✅ plus d'appel récursif
    }

    @Override
    public List<Vehicule> getVehiculesCategorieAndTarifJournalierBetween(CategorieVehicule categorie, BigDecimal min, BigDecimal max) {
        return vehiculeRepository.findByCategorieAndTarifJournalierBetween(categorie, min, max);
    }

    private Vehicule chargerVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule"));
    }

    private Equipement chargerEquipement(Long id) {
        return equipementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement"));
    }
}