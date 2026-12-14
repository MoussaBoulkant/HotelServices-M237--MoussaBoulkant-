package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;

/** Gère les réservations dans une liste locale et isolée. */
public class ReservationService {
    private final List<Reservation> reservations = new ArrayList<>();
    private final DisponibiliteService disponibiliteService;
    private final NotificationService notificationService;
    private int prochainNumero = 1;

    /**
     * Crée le service de réservation.
     *
     * @param disponibiliteService le service qui vérifie la disponibilité
     * @param notificationService le service qui simule les notifications
     */
    public ReservationService(DisponibiliteService disponibiliteService,
                              NotificationService notificationService) {
        this.disponibiliteService = disponibiliteService;
        this.notificationService = notificationService;
    }

    /**
     * Réserve une chambre si elle est disponible pour la demande.
     *
     * @param chambre la chambre à réserver
     * @param demande la demande de séjour
     * @param idClient l'identifiant du client, obligatoire
     * @return la réservation créée, ou null si la chambre n'est pas disponible
     * @throws IllegalArgumentException si l'identifiant du client est absent ou vide
     */
    public Reservation reserver(Chambre chambre, Demande demande, String idClient) {
        if (idClient == null || idClient.isBlank()) {
            throw new IllegalArgumentException("Le client générique est obligatoire.");
        }
        if (!disponibiliteService.disponible(chambre, demande, reservations)) {
            return null;
        }

        String id = String.format("R%02d", prochainNumero);
        prochainNumero++;
        Reservation reservation = new Reservation(id, idClient, chambre.getNumero(),
                demande.getArrivee(), demande.getDepart());
        reservations.add(reservation);
        notificationService.simuler(idClient, "Réservation confirmée : " + id);
        return reservation;
    }

    /**
     * Consulte une réservation. Un client ne voit que ses propres réservations.
     *
     * @param idReservation l'identifiant de la réservation
     * @param idActeur l'identifiant de la personne qui consulte
     * @param reception true si l'acteur appartient à la réception
     * @return la réservation, ou null si elle est introuvable ou inaccessible
     */
    public Reservation consulter(String idReservation, String idActeur,
                                 boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return null;
        }
        if (!reception && !reservation.appartientA(idActeur)) {
            return null;
        }
        return reservation;
    }

    /**
     * Annule une réservation. Un client ne peut annuler que ses propres réservations.
     *
     * @param idReservation l'identifiant de la réservation
     * @param idActeur l'identifiant de la personne qui annule
     * @param reception true si l'acteur appartient à la réception
     * @return true si l'annulation a eu lieu, false sinon
     */
    public boolean annuler(String idReservation, String idActeur, boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return false;
        }
        if (!reception && !reservation.appartientA(idActeur)) {
            return false;
        }
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            return false;
        }

        reservation.annuler();
        notificationService.simuler(idActeur, "Réservation annulée : " + idReservation);
        return true;
    }

    /**
     * Retourne les réservations conservées en mémoire.
     *
     * @return une vue non modifiable des réservations
     */
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    private Reservation trouver(String idReservation) {
        if (reservations.size() == 0) {
            return null;
        }
        for (Reservation reservation : reservations) {
            if (reservation.getId().equals(idReservation)) {
                return reservation;
            }
        }
        return null;
    }
}
