package ma.est.hotelservices.service;

import static ma.est.hotelservices.FabriqueDeDonnees.ANNEE;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DisponibiliteServiceTest {
    private DisponibiliteService service;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        service = new DisponibiliteService();
        chambre = new Chambre("CH101", 2);
    }

    // ---------- Tests existants (TP1) ----------

    @Test
    void chambreNulleDoitEtreRefusee() {
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(null, demande, List.of()));
    }

    @Test
    void demandeNulleDoitEtreRefusee() {
        assertFalse(service.disponible(chambre, null, List.of()));
    }

    @Test
    void listeVideDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);

        assertTrue(service.disponible(chambre, demande, List.of()));
    }

    @Test
    void departEtArriveeLeMemeJourNeDoiventPasEntrerEnConflit() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(10, 12, 2);

        assertTrue(service.disponible(chambre, demande, List.of(reservation)));
    }

    @Test
    void deuxNuitsCommunesDoiventProvoquerUnRefus() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(chambre, demande, List.of(reservation)));
    }

    // ---------- Nouveaux tests (TP2 - Partie 1) ----------

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 3})
    void capaciteInvalideDoitEtreRefusee(int nbPersonnes) {
        // Arrange
        Demande demande = demande(8, 12, nbPersonnes);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of());

        // Assert
        assertFalse(resultat);
    }

    @ParameterizedTest
    @CsvSource({"10, 10", "12, 10"})
    void datesInvalidesDoiventEtreRefusees(int jourArrivee, int jourDepart) {
        // Arrange
        Demande demande = demande(jourArrivee, jourDepart, 2);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of());

        // Assert
        assertFalse(resultat);
    }

    @Test
    void arriveeOuDepartNulDoitEtreRefuse() {
        // Arrange
        Demande sansArrivee = new Demande(null, LocalDate.of(ANNEE, 6, 10), 2);
        Demande sansDepart = new Demande(LocalDate.of(ANNEE, 6, 8), null, 2);

        // Act + Assert
        assertAll(
            () -> assertFalse(service.disponible(chambre, sansArrivee, List.of())),
            () -> assertFalse(service.disponible(chambre, sansDepart, List.of()))
        );
    }

    @ParameterizedTest
    @CsvSource({
        "2, 5, true",
        "10, 12, true",
        "8, 12, false",
        "4, 11, false"
    })
    void bornesDeSejourFaceAUneReservationExistante(int jourArrivee, int jourDepart,
                                                    boolean attendu) {
        // Arrange
        List<Reservation> existantes = List.of(reservation(5, 10));
        Demande demande = demande(jourArrivee, jourDepart, 2);

        // Act
        boolean resultat = service.disponible(chambre, demande, existantes);

        // Assert
        assertEquals(attendu, resultat);
    }

    @Test
    void listeDeReservationsNulleNeDoitPasLeverDeNullPointerException() {
        // Arrange
        Demande demande = demande(8, 12, 2);

        // Act + Assert
        assertTrue(service.disponible(chambre, demande, null));
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(ANNEE, 6, jourArrivee),
                LocalDate.of(ANNEE, 6, jourDepart), personnes);
    }

    private Reservation reservation(int jourArrivee, int jourDepart) {
        return new Reservation("R01", "C01", "CH101",
                LocalDate.of(ANNEE, 6, jourArrivee),
                LocalDate.of(ANNEE, 6, jourDepart));
    }
}
