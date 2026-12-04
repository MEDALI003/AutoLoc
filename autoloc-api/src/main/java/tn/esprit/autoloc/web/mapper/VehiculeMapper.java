package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

@Mapper(componentModel ="spring")
public interface VehiculeMapper {
    @Mapping(source = "immatriculation", target = "immatriculation")
    @Mapping(source ="marque",  target ="marque")
    @Mapping(source ="modele",  target ="modele")
    @Mapping(source ="tarifJournalier",  target ="tarifJournalier")
    @Mapping(source ="agence.nom",  target ="nomAgence")
    VehiculeDTO toDto(Vehicule vehicule);
}
