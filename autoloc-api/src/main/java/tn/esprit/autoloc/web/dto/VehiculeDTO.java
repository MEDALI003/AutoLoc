package tn.esprit.autoloc.web.dto;

import lombok.Getter;
import lombok.Setter;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;

@Getter
@Setter
public class VehiculeDTO {

    private String immatriculation;
    private String marque;
    private String modele;
    private BigDecimal tarifJournalier;
    private String NomAgence;


}
