package ca.vinaitsolution.pci.extraction.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.TransactionDuTenant;
import ca.vinaitsolution.pci.extraction.application.port.IdentitesEntraOdbc;
import ca.vinaitsolution.pci.extraction.domaine.exception.IdentiteEntraDejaRattachee;
import ca.vinaitsolution.pci.extraction.domaine.exception.IdentiteEntraIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.StoredProcedureQuery;

import java.sql.SQLException;
import java.util.Optional;
import java.util.Set;

/**
 * Rattachement d'une identité Entra ID par la procédure {@code rapports_interne.rattacher_identite} (ST-77, ADR 0064), appelée en
 * procédure stockée JPA dans la portée du tenant : la base en tire le tenant, crée l'utilisateur {@code FROM EXTERNAL PROVIDER} et
 * annule tout en cas d'échec. Les erreurs de la base deviennent des refus métier : identité déjà rattachée (violation d'unicité du nom),
 * identité que le serveur ne résout pas (Entra ID ne la connaît pas, ou le serveur n'est pas relié à Entra ID).
 */
public class IdentitesEntraAdaptateur implements IdentitesEntraOdbc {

    /** Violations d'unicité de SQL Server : clé primaire ou contrainte unique (2627), index unique (2601). */
    static final Set<Integer> DEJA_RATTACHEE = Set.of(2627, 2601);
    /**
     * Principal externe introuvable ou de type non pris en charge (33130, Azure SQL) ; Entra ID non configuré pour l'instance (37525,
     * SQL Server hors Azure, dont le conteneur de développement). Numéros lus dans {@code sys.messages}.
     */
    static final Set<Integer> INTROUVABLE = Set.of(33130, 37525);

    private final EntityManager entites;
    private final TransactionDuTenant transaction;

    public IdentitesEntraAdaptateur(EntityManager entites, TransactionDuTenant transaction) {
        this.entites = entites;
        this.transaction = transaction;
    }

    @Override
    public void rattacher(LocataireId locataire, CompteOdbc compte) {
        transaction.executer(locataire, () -> appeler(compte));
    }

    private void appeler(CompteOdbc compte) {
        StoredProcedureQuery appel = entites.createStoredProcedureQuery("rapports_interne.rattacher_identite");
        for (int rang = 1; rang <= 3; rang++) {
            appel.registerStoredProcedureParameter(rang, String.class, ParameterMode.IN);
        }
        appel.setParameter(1, compte.nom().valeur()).setParameter(2, compte.libelle().valeur()).setParameter(3, compte.creePar().sujet());
        try {
            appel.execute();
        } catch (PersistenceException erreur) {
            throw traduire(erreur);
        }
    }

    static RuntimeException traduire(PersistenceException erreur) {
        Optional<Integer> code = codeSgbd(erreur);
        if (code.filter(DEJA_RATTACHEE::contains).isPresent()) {
            return new IdentiteEntraDejaRattachee();
        }
        if (code.filter(INTROUVABLE::contains).isPresent()) {
            return new IdentiteEntraIntrouvable();
        }
        return erreur;
    }

    private static Optional<Integer> codeSgbd(Throwable erreur) {
        for (Throwable cause = erreur; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql) {
                return Optional.of(sql.getErrorCode());
            }
        }
        return Optional.empty();
    }
}
