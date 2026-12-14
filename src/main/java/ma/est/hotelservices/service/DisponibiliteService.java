package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    /**
     * Indique si la chambre peut accepter la demande.
     *
     * @param chambre la chambre à tester
     * @param demande la demande de séjour
     * @param reservations les réservations existantes, éventuellement null
     * @return true si la demande est valide, tient dans la chambre et sans conflit
     */
    public boolean disponible(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {
        return demandeAcceptable(chambre, demande)
                && aucunConflit(chambre, demande, reservations);
    }

    /** Vérifie que la chambre et la demande existent, avec des dates et un effectif valides. */
    private boolean demandeAcceptable(Chambre chambre, Demande demande) {
        if (chambre == null || demande == null) {
            return false;
        }
        return demande.datesValides() && capaciteSuffisante(chambre, demande);
    }

    /** Vérifie que le nombre de personnes est positif et ne dépasse pas la capacité. */
    private boolean capaciteSuffisante(Chambre chambre, Demande demande) {
        int personnes = demande.getNombrePersonnes();
        return personnes > 0 && personnes <= chambre.getCapacite();
    }

    /** Vérifie qu'aucune réservation existante n'est en conflit avec la demande. */
    private boolean aucunConflit(Chambre chambre, Demande demande,
                                 List<Reservation> reservations) {
        return reservations == null
                || reservations.stream()
                        .noneMatch(r -> r.estEnConflit(chambre, demande));
    }
}
