package ma.est.hotelservices.service;

import static ma.est.hotelservices.FabriqueDeDonnees.ANNEE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReservationIntegrationTest {

    private DisponibiliteService dispo;
    private NotificationService notif;
    private ReservationService reservationService;

    @BeforeEach
    void prepare() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        reservationService = new ReservationService(dispo, notif);
    }

    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(LocalDate.of(ANNEE, 7, 10), LocalDate.of(ANNEE, 7, 15), 2);
        Demande demandeC02 = new Demande(LocalDate.of(ANNEE, 7, 12), LocalDate.of(ANNEE, 7, 14), 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    void annulationLibereLaChambre_pourUnAutreClient() {
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(LocalDate.of(ANNEE, 7, 10), LocalDate.of(ANNEE, 7, 15), 2);
        Demande demandeC02 = new Demande(LocalDate.of(ANNEE, 7, 12), LocalDate.of(ANNEE, 7, 14), 2);
        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        assertNotNull(r1);
        assertNull(reservationService.reserver(ch101, demandeC02, "C02"));
        assertTrue(reservationService.annuler(r1.getId(), "C01", false));

        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        assertNotNull(r2);
        List<Reservation> actives = reservationService.getReservations().stream()
                .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
                .collect(Collectors.toList());
        assertEquals(1, actives.size());
        assertTrue(actives.contains(r2));
        assertEquals(3, notif.getNotifications().size());
    }

    @Test
    void consultationClient_filtreUniquementSesReservations() {
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 2);
        Demande periode1 = new Demande(LocalDate.of(ANNEE, 7, 1), LocalDate.of(ANNEE, 7, 5), 2);
        Demande periode2 = new Demande(LocalDate.of(ANNEE, 7, 10), LocalDate.of(ANNEE, 7, 15), 2);

        Reservation c01a = reservationService.reserver(ch101, periode1, "C01");
        Reservation c01b = reservationService.reserver(ch101, periode2, "C01");
        Reservation c02 = reservationService.reserver(ch102, periode1, "C02");

        List<Reservation> deC01 = reservationService.getReservations().stream()
                .filter(r -> r.appartientA("C01")).collect(Collectors.toList());
        List<Reservation> deC02 = reservationService.getReservations().stream()
                .filter(r -> r.appartientA("C02")).collect(Collectors.toList());
        assertEquals(List.of(c01a, c01b), deC01);
        assertEquals(List.of(c02), deC02);

        assertNotNull(reservationService.consulter(c01a.getId(), "C01", false));
        assertNull(reservationService.consulter(c02.getId(), "C01", false));
        assertNotNull(reservationService.consulter(c02.getId(), "RECEPTION", true));

        assertEquals(3, reservationService.getReservations().size());
    }
}
