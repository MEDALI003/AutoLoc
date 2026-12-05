package tn.esprit.autoloc.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "reservation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReservation;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutReservation statut;

    // FK client_id
    @ManyToOne
    @JoinColumn(name = "client_id")
    @JsonIgnoreProperties("reservations")
    private Client client;

    // FK vehicule_id
    @ManyToOne
    @JoinColumn(name = "vehicule_id")
    @JsonIgnoreProperties({"reservations", "equipements", "agence"})
    private Vehicule vehicule;

    // FK contrat_id
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "contrat_id", unique = true)
    @JsonManagedReference("reservation-contrat")
    private Contrat contrat;

    public void etablirContrat(Contrat nouveauContrat) {
        this.contrat = nouveauContrat;
        nouveauContrat.setReservation(this);
    }

    public void retirerContrat() {
        if (contrat != null) {
            contrat.setReservation(null);
            contrat = null;
        }
    }
}