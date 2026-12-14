package ma.est.hotelservices.modele;

/** Une notification simulée, sans envoi vers un service externe. */
public class Notification {
    private final String destinataire;
    private final String message;

    /**
     * Crée une notification.
     *
     * @param destinataire le destinataire de la notification
     * @param message le contenu de la notification
     */
    public Notification(String destinataire, String message) {
        this.destinataire = destinataire;
        this.message = message;
    }

    /**
     * Retourne le destinataire.
     *
     * @return le destinataire de la notification
     */
    public String getDestinataire() {
        return destinataire;
    }

    /**
     * Retourne le message.
     *
     * @return le contenu de la notification
     */
    public String getMessage() {
        return message;
    }
}
