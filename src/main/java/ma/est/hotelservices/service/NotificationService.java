package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.est.hotelservices.modele.Notification;

/** Conserve les notifications en mémoire, sans aucun envoi réel. */
public class NotificationService {
    private final List<Notification> notifications = new ArrayList<>();

    /**
     * Simule l'envoi d'une notification et la conserve en mémoire.
     *
     * @param destinataire le destinataire de la notification
     * @param message le contenu de la notification
     */
    public void simuler(String destinataire, String message) {
        notifications.add(new Notification(destinataire, message));
        System.out.println("Notification pour " + destinataire + " : " + message);
    }

    /**
     * Retourne les notifications simulées.
     *
     * @return une vue non modifiable des notifications
     */
    public List<Notification> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }
}
