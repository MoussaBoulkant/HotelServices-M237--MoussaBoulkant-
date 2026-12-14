package ma.est.hotelservices.modele;

import java.time.LocalDate;

/** Une réservation conservée uniquement en mémoire. */
public class Reservation {
    private final String id;
    private final String idClient;
    private final String numeroChambre;
    private final LocalDate arrivee;
    private final LocalDate depart;
    private StatutReservation statut;

    /**
     * Crée une réservation avec le statut confirmée.
     *
     * @param id l'identifiant de la réservation
     * @param idClient l'identifiant du client
     * @param numeroChambre le numéro de la chambre réservée
     * @param arrivee la date d'arrivée
     * @param depart la date de départ
     */
    public Reservation(String id, String idClient, String numeroChambre,
                       LocalDate arrivee, LocalDate depart) {
        this.id = id;
        this.idClient = idClient;
        this.numeroChambre = numeroChambre;
        this.arrivee = arrivee;
        this.depart = depart;
        this.statut = StatutReservation.CONFIRMEE;
    }

    /**
     * Retourne l'identifiant de la réservation.
     *
     * @return l'identifiant de la réservation
     */
    public String getId() {
        return id;
    }

    /**
     * Retourne l'identifiant du client.
     *
     * @return l'identifiant du client
     */
    public String getIdClient() {
        return idClient;
    }

    /**
     * Retourne le numéro de la chambre réservée.
     *
     * @return le numéro de la chambre
     */
    public String getNumeroChambre() {
        return numeroChambre;
    }

    /**
     * Retourne la date d'arrivée.
     *
     * @return la date d'arrivée
     */
    public LocalDate getArrivee() {
        return arrivee;
    }

    /**
     * Retourne la date de départ.
     *
     * @return la date de départ
     */
    public LocalDate getDepart() {
        return depart;
    }

    /**
     * Retourne le statut de la réservation.
     *
     * @return le statut courant
     */
    public StatutReservation getStatut() {
        return statut;
    }

    /**
     * Passe la réservation au statut annulée.
     */
    public void annuler() {
        this.statut = StatutReservation.ANNULEE;
    }

    /**
     * Indique si la réservation appartient au client donné.
     *
     * @param idClient l'identifiant du client à tester
     * @return true si la réservation appartient à ce client
     */
    public boolean appartientA(String idClient) {
        return this.idClient.equals(idClient);
    }

    /** Les intervalles utilisés sont de la forme [arrivée, départ[. */
    public boolean chevauche(Demande demande) {
        return arrivee.isBefore(demande.getDepart())
                && demande.getArrivee().isBefore(depart);
    }

    /**
     * Indique si cette réservation empêche la demande pour la chambre donnée.
     * Une réservation annulée ou portant sur une autre chambre n'est jamais en conflit.
     *
     * @param chambre la chambre visée par la demande
     * @param demande la demande de séjour
     * @return true si la réservation est active, sur la même chambre et chevauche la demande
     */
    public boolean estEnConflit(Chambre chambre, Demande demande) {
        if (statut == StatutReservation.ANNULEE) {
            return false;
        }
        if (!numeroChambre.equals(chambre.getNumero())) {
            return false;
        }
        return chevauche(demande);
    }
}
