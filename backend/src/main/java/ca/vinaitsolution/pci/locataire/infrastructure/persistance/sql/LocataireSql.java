package ca.vinaitsolution.pci.locataire.infrastructure.persistance.sql;

/**
 * Requêtes du registre {@code locataire.locataire}. Console plateforme : portée plateforme posée par l'adaptateur (ADR 0011) ;
 * contrôle du tenant actif : portée du tenant (la RLS ne lui montre que sa ligne).
 */
public final class LocataireSql {

    static final String COLONNES = "locataire_id, code, nom, langues_actives, fuseau_horaire, administrateur_initial, "
            + "motif_suspension";
    public static final String INSERTION = "INSERT INTO locataire.locataire (" + COLONNES + ") VALUES (:id, :code, :nom, "
            + ":langues, :fuseau, :administrateur, :motif)";
    public static final String MISE_A_JOUR_SUSPENSION = "UPDATE locataire.locataire SET motif_suspension = :motif, "
            + "modifie_le = now() WHERE locataire_id = :id";
    public static final String PAR_IDENTIFIANT = "SELECT " + COLONNES + " FROM locataire.locataire WHERE locataire_id = :id";
    public static final String LISTE = "SELECT " + COLONNES + " FROM locataire.locataire ORDER BY code "
            + "LIMIT :limite OFFSET :decalage";
    public static final String NOMBRE = "SELECT count(*) FROM locataire.locataire";
    public static final String EST_ACTIF = "SELECT motif_suspension IS NULL FROM locataire.locataire WHERE locataire_id = :id";

    public static final String EST_ADMINISTRATEUR_INITIAL = "SELECT administrateur_initial = :sujet FROM locataire.locataire "
            + "WHERE locataire_id = :id";

    private LocataireSql() {
    }
}
