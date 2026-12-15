package ma.est.hotelservices.service;

import static ma.est.hotelservices.FabriqueDeDonnees.ANNEE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RechercheIntegrationTest {

    private DisponibiliteService dispo;
    private NotificationService notif;
    private RechercheService recherche;
    private ReservationService reservationService;
    private List<Chambre> catalogue;
    private Reservation reservationC01;

    @BeforeEach
    void prepare() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        recherche = new RechercheService();
        reservationService = new ReservationService(dispo, notif);
        catalogue = List.of(
                new Chambre("CH101", 2),
                new Chambre("CH102", 4),
                new Chambre("CH103", 2));
        Demande sejourC01 = new Demande(LocalDate.of(ANNEE, 8, 1), LocalDate.of(ANNEE, 8, 5), 2);
        reservationC01 = reservationService.reserver(catalogue.get(0), sejourC01, "C01");
    }

    private List<String> numeros(List<Chambre> chambres) {
        return chambres.stream().map(Chambre::getNumero).collect(Collectors.toList());
    }

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        assertNotNull(reservationC01);
        Demande pour2 = new Demande(LocalDate.of(ANNEE, 8, 2), LocalDate.of(ANNEE, 8, 4), 2);
        Demande pour3 = new Demande(LocalDate.of(ANNEE, 8, 2), LocalDate.of(ANNEE, 8, 4), 3);

        List<Chambre> dispo2 = recherche.rechercher(
                catalogue, pour2, reservationService.getReservations(), dispo);
        List<Chambre> dispo3 = recherche.rechercher(
                catalogue, pour3, reservationService.getReservations(), dispo);

        assertEquals(List.of("CH102", "CH103"), numeros(dispo2));
        assertEquals(List.of("CH102"), numeros(dispo3));
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {
        assertNotNull(reservationC01);
        Demande pour2 = new Demande(LocalDate.of(ANNEE, 8, 2), LocalDate.of(ANNEE, 8, 4), 2);

        boolean annulee = reservationService.annuler(reservationC01.getId(), "C01", false);
        List<Chambre> resultat = recherche.rechercher(
                catalogue, pour2, reservationService.getReservations(), dispo);

        assertTrue(annulee);
        assertEquals(List.of("CH101", "CH102", "CH103"), numeros(resultat));
    }
}
