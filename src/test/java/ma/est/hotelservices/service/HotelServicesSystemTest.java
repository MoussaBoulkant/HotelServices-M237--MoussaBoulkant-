package ma.est.hotelservices.service;

import static ma.est.hotelservices.FabriqueDeDonnees.ANNEE;
import static ma.est.hotelservices.FabriqueDeDonnees.CAPACITE_STANDARD;
import static ma.est.hotelservices.FabriqueDeDonnees.NB_CHAMBRES;
import static ma.est.hotelservices.FabriqueDeDonnees.NB_CHAMBRES_LIBRES;
import static ma.est.hotelservices.FabriqueDeDonnees.NB_CHAMBRES_RESERVEES;
import static ma.est.hotelservices.FabriqueDeDonnees.SEUIL_MS;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.Test;

class HotelServicesSystemTest {

    @Test
    void parcoursCompletClientEtReception() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        List<Chambre> catalogue = List.of(new Chambre("CH101", 2), new Chambre("CH102", 4));
        Demande sejour = new Demande(LocalDate.of(ANNEE, 8, 10), LocalDate.of(ANNEE, 8, 15), 2);

        List<Chambre> dispoAvant = recherche.rechercher(
                catalogue, sejour, reservationService.getReservations(), dispo);
        Reservation r1 = reservationService.reserver(dispoAvant.get(0), sejour, "C01");
        assertNotNull(r1);
        Reservation r2 = reservationService.reserver(catalogue.get(0), sejour, "C02");
        boolean annulee = reservationService.annuler(r1.getId(), "RECEPTION", true);
        List<Chambre> dispoApres = recherche.rechercher(
                catalogue, sejour, reservationService.getReservations(), dispo);

        assertAll(
                () -> assertEquals(2, dispoAvant.size()),
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertEquals(2, dispoApres.size()),
                () -> assertEquals(2, notif.getNotifications().size())
        );
    }

    @Test
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        List<Chambre> catalogue = List.of(ch101, ch102);
        Demande datesInvalides =
                new Demande(LocalDate.of(ANNEE, 9, 15), LocalDate.of(ANNEE, 9, 10), 4);
        Demande demandeCorrigee =
                new Demande(LocalDate.of(ANNEE, 9, 10), LocalDate.of(ANNEE, 9, 14), 4);

        List<Chambre> recherche1 = recherche.rechercher(
                catalogue, datesInvalides, reservationService.getReservations(), dispo);
        List<Chambre> recherche2 = recherche.rechercher(
                catalogue, demandeCorrigee, reservationService.getReservations(), dispo);
        Reservation surCh101 = reservationService.reserver(ch101, demandeCorrigee, "C03");
        Reservation surCh102 = reservationService.reserver(ch102, demandeCorrigee, "C03");

        assertAll(
                () -> assertEquals(0, recherche1.size()),
                () -> assertEquals(1, recherche2.size()),
                () -> assertEquals("CH102", recherche2.get(0).getNumero()),
                () -> assertNull(surCh101),
                () -> assertNotNull(surCh102),
                () -> assertEquals(1, notif.getNotifications().size())
        );
    }

    @Test
    void performanceRechercheCatalogueVolumineux_moinsDeSeuilMs() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        Demande periode = new Demande(LocalDate.of(ANNEE, 10, 1), LocalDate.of(ANNEE, 10, 5), 2);

        List<Chambre> catalogue = new ArrayList<>();
        for (int i = 1; i <= NB_CHAMBRES; i++) {
            catalogue.add(new Chambre(String.format("CH%03d", i), CAPACITE_STANDARD));
        }
        for (int i = 0; i < NB_CHAMBRES_RESERVEES; i++) {
            assertNotNull(reservationService.reserver(catalogue.get(i), periode, "C" + i));
        }

        List<Chambre> resultat = assertTimeout(Duration.ofMillis(SEUIL_MS), () ->
                recherche.rechercher(catalogue, periode, reservationService.getReservations(), dispo));

        assertEquals(NB_CHAMBRES_LIBRES, resultat.size());
        List<String> numeros = resultat.stream().map(Chambre::getNumero).collect(Collectors.toList());
        assertEquals(String.format("CH%03d", NB_CHAMBRES_RESERVEES + 1), numeros.get(0));
        assertEquals(String.format("CH%03d", NB_CHAMBRES), numeros.get(NB_CHAMBRES_LIBRES - 1));
    }
}
