package ma.est.hotelservices;

/** Constantes partagées par les tests : année des séjours et seuils de volumétrie. */
public final class FabriqueDeDonnees {
    /** Année utilisée pour toutes les dates de séjour des tests. */
    public static final int ANNEE = 2027;

    /** Nombre de chambres du catalogue volumineux (test de performance). */
    public static final int NB_CHAMBRES = 500;

    /** Nombre de chambres déjà réservées avant la recherche (test de performance). */
    public static final int NB_CHAMBRES_RESERVEES = 200;

    /** Nombre de chambres attendues libres après les réservations. */
    public static final int NB_CHAMBRES_LIBRES = NB_CHAMBRES - NB_CHAMBRES_RESERVEES;

    /** Durée maximale autorisée pour la recherche sur le catalogue volumineux. */
    public static final long SEUIL_MS = 100;

    /** Capacité utilisée pour les chambres génériques du catalogue volumineux. */
    public static final int CAPACITE_STANDARD = 2;

    private FabriqueDeDonnees() {
        // Classe utilitaire : pas d'instanciation.
    }
}
