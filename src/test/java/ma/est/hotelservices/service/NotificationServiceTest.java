package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ma.est.hotelservices.modele.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NotificationServiceTest {
    private NotificationService service;

    @BeforeEach
    void preparer() {
        service = new NotificationService();
    }

    @DisplayName("simuler() enregistre une notification avec le bon destinataire et message")
    @Test
    void simulerDoitEnregistrerUneNotification() {
        // Act
        service.simuler("C01", "Confirmation R01");

        // Assert
        Notification notification = service.getNotifications().get(0);
        assertAll(
            () -> assertEquals(1, service.getNotifications().size()),
            () -> assertEquals("C01", notification.getDestinataire()),
            () -> assertEquals("Confirmation R01", notification.getMessage())
        );
    }

    @DisplayName("La liste retournée par getNotifications() est non modifiable")
    @Test
    void listeDesNotificationsDoitEtreNonModifiable() {
        // Arrange
        service.simuler("C01", "Confirmation R01");

        // Act + Assert
        assertThrows(UnsupportedOperationException.class,
                () -> service.getNotifications().clear());
    }
}
