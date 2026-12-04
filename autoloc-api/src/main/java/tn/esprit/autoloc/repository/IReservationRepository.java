package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""

            SELECT res 
        FROM Reservation res 
            WHERE res.dateDebut<:d
        """)
    static List<Reservation>afficherReservationparDate(@Param("d") LocalDate date) {
        return null;
    }


}
