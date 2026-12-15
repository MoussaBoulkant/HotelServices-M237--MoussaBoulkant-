package ma.est.hotelservices.service;

import static ma.est.hotelservices.FabriqueDeDonnees.ANNEE;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {
    private ReservationService service;
    private NotificationService notificationService;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        DisponibiliteService disponibiliteService = new DisponibiliteService();
        notificationService = new NotificationService();
        service = new ReservationService(disponibiliteService, notificationService);
        chambre = new Chambre("CH101", 2);
    }

    // ---------- reserver() ----------

    @Test
    void reservationDisponibleDoitEtreConfirmeeEtNotifieeLocalement() {
        // Act
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        // Assert
        assertNotNull(reservation);
        assertAll(
            () -> assertEquals("R01", reservation.getId()),
            () -> assertEquals("C01", reservation.getIdClient()),
            () -> assertEquals("CH101", reservation.getNumeroChambre()),
            () -> assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut())
        );
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
        assertEquals("C01", notificationService.getNotifications().get(0)
                .getDestinataire());
    }

    @Test
    void reservationEnConflitNeDoitPasEtreAjoutee() {
        service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.reserver(chambre, demande(8, 12, 2), "C02");

        assertNull(resultat);
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    void identifiantClientVideDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), " "));
        assertEquals(0, service.getReservations().size());
    }

    @Test
    void identifiantClientNulDoitEtreRefuse() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), null));
        assertEquals(0, service.getReservations().size());
    }

    // ---------- consulter() ----------

    @Test
    void proprietaireDoitPouvoirConsulterSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        assertNotNull(reservation);

        Reservation resultat = service.consulter(reservation.getId(), "C01", false);

        assertSame(reservation, resultat);
    }

    @Test
    void autreClientNeDoitPasPouvoirConsulterLaReservation() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        assertNotNull(reservation);

        // Act
        Reservation resultat = service.consulter(reservation.getId(), "C02", false);

        // Assert
        assertNull(resultat);
    }

    @Test
    void receptionDoitPouvoirConsulterLaReservationDunClient() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        assertNotNull(reservation);

        // Act
        Reservation resultat = service.consulter(reservation.getId(), "REC01", true);

        // Assert
        assertSame(reservation, resultat);
    }

    @Test
    void consultationDunIdentifiantInexistantDoitRetournerNull() {
        // Liste vide
        assertNull(service.consulter("R99", "C01", false));

        // Liste non vide
        service.reserver(chambre, demande(5, 10, 2), "C01");
        assertNull(service.consulter("R99", "C01", false));
    }

    @Test
    void consultationAvecUnIdentifiantEquivalentMaisDistinctDoitTrouverLaReservation() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        assertNotNull(reservation);
        String idEquivalent = new String(reservation.getId());

        // Act
        Reservation resultat = service.consulter(idEquivalent, "C01", false);

        // Assert
        assertSame(reservation, resultat);
    }

    // ---------- annuler() ----------

    @Test
    void proprietaireDoitPouvoirAnnulerSaReservation() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        assertNotNull(reservation);

        // Act
        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        // Assert
        assertAll(
            () -> assertTrue(resultat),
            () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()),
            () -> assertEquals(2, notificationService.getNotifications().size())
        );
    }

    @Test
    void receptionDoitPouvoirAnnulerLaReservationDunClient() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        assertNotNull(reservation);

        // Act
        boolean resultat = service.annuler(reservation.getId(), "REC01", true);

        // Assert
        assertTrue(resultat);
    }

    @Test
    void doubleAnnulationDoitEtreRefuseeSansNouvelleNotification() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        assertNotNull(reservation);
        service.annuler(reservation.getId(), "C01", false);
        int notificationsApresPremiereAnnulation =
                notificationService.getNotifications().size();

        // Act
        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        // Assert
        assertFalse(resultat);
        assertEquals(notificationsApresPremiereAnnulation,
                notificationService.getNotifications().size());
    }

    @Test
    void annulationDunIdentifiantInexistantDoitRetournerFalse() {
        assertFalse(service.annuler("R99", "C01", false));
    }

    @Test
    void clientNeDoitPasAnnulerLaReservationDunAutreClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        assertNotNull(reservation);

        boolean resultat = service.annuler(reservation.getId(), "C02", false);

        assertFalse(resultat);
        assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut());
        assertEquals(1, notificationService.getNotifications().size());
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(ANNEE, 6, jourArrivee),
                LocalDate.of(ANNEE, 6, jourDepart), personnes);
    }
}
