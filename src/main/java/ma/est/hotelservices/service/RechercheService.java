package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Recherche les chambres qui satisfont une demande. */
public class RechercheService {

    /**
     * Recherche les chambres disponibles pour une demande.
     *
     * @param chambres les chambres de l'hôtel
     * @param demande la demande de séjour
     * @param reservations les réservations existantes
     * @param disponibiliteService le service qui vérifie la disponibilité
     * @return les chambres disponibles, ou une liste vide si les entrées sont invalides
     */
    public List<Chambre> rechercher(List<Chambre> chambres, Demande demande,
                                    List<Reservation> reservations,
                                    DisponibiliteService disponibiliteService) {
        List<Chambre> resultat = new ArrayList<>();
        if (!entreesValides(chambres, demande, disponibiliteService)) {
            return resultat;
        }
        for (Chambre chambre : chambres) {
            if (disponibiliteService.disponible(chambre, demande, reservations)) {
                resultat.add(chambre);
            }
        }
        return resultat;
    }

    /**
     * Convertit un texte en capacité entière.
     *
     * @param texte le texte à convertir
     * @return la valeur entière, ou 0 si le texte n'est pas un nombre valide
     */
    public int convertirCapacite(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return 0;
        }
    }

    /** Vérifie que les chambres, le service et une demande aux dates valides sont fournis. */
    private boolean entreesValides(List<Chambre> chambres, Demande demande,
                                   DisponibiliteService disponibiliteService) {
        return chambres != null
                && disponibiliteService != null
                && demande != null
                && demande.datesValides();
    }
}
