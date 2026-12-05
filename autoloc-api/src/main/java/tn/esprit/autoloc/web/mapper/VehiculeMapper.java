package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponseDTO;
import tn.esprit.autoloc.web.dto.VehiculeResumeDTO;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {

    // 1. Entité -> DTO détaillé
    @Mapping(target = "id", source = "idVehicule")
    @Mapping(target = "nomAgence", source = "agence.nom")
    @Mapping(target = "equipements", source = "equipements")
    VehiculeResponseDTO toDto(Vehicule vehicule);

    // 2. Entité -> DTO résumé (l'identifiant s'appelle idVehicule dans l'entité)
    @Mapping(target = "id", source = "idVehicule")
    VehiculeResumeDTO toResumeDto(Vehicule vehicule);

    List<VehiculeResumeDTO> toResumeDtoList(List<Vehicule> vehicules);

    // 3. DTO -> Entité
    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "statut", constant = "DISPONIBLE")
    @Mapping(target = "agence", ignore = true)          // résolue par le service
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    Vehicule toEntity(VehiculeRequestDTO dto);

    // 4. Conversion d'un élément de la collection d'équipements
    default String toLibelle(Equipement equipement) {
        return equipement.getLibelle();
    }
}
