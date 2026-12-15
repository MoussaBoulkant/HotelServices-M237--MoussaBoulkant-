package ma.est.hotelservices.modele;

import static ma.est.hotelservices.FabriqueDeDonnees.ANNEE;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DemandeTest {

    @Test
    void arriveeNulleDoitRendreLesDatesInvalides() {
        Demande demande = new Demande(null, LocalDate.of(ANNEE, 6, 10), 2);

        assertFalse(demande.datesValides());
    }

    @Test
    void departNulDoitRendreLesDatesInvalides() {
        Demande demande = new Demande(LocalDate.of(ANNEE, 6, 8), null, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    void arriveeEgaleAuDepartDoitRendreLesDatesInvalides() {
        assertFalse(demande(10, 10, 2).datesValides());
    }

    @Test
    void datesInverseesDoiventRendreLesDatesInvalides() {
        assertFalse(demande(12, 10, 2).datesValides());
    }


    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(ANNEE, 6, jourArrivee),
                LocalDate.of(ANNEE, 6, jourDepart), personnes);
    }
}
