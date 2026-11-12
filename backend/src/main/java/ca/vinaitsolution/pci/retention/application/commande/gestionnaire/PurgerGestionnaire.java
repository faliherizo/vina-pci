package ca.vinaitsolution.pci.retention.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.retention.application.commande.PurgerCommande;
import ca.vinaitsolution.pci.retention.application.port.Destruction;
import ca.vinaitsolution.pci.retention.domaine.entite.DureesRetention;
import ca.vinaitsolution.pci.retention.domaine.entite.Purge;
import ca.vinaitsolution.pci.retention.domaine.port.DureesRetentionRepository;
import ca.vinaitsolution.pci.retention.domaine.port.RegistrePurgesRepository;
import ca.vinaitsolution.pci.retention.domaine.valeur.CategorieRetention;
import ca.vinaitsolution.pci.retention.domaine.valeur.PurgeId;

import java.time.Instant;
import java.util.Arrays;

/**
 * Purge un lot par catégorie dont le tenant a fixé la durée (MT-08 b, règles 2 et 3) ; une purge non vide est consignée. Un gros
 * arriéré se résorbe sur plusieurs passages.
 */
public class PurgerGestionnaire {

    public static final int LOT = 1000;

    private final DureesRetentionRepository politiques;
    private final Destruction destruction;
    private final RegistrePurgesRepository registre;
    private final Services services;

    /** Horloge et identifiants. */
    public record Services(Horloge horloge, GenerateurIdentifiant generateur) {
    }

    public PurgerGestionnaire(DureesRetentionRepository politiques, Destruction destruction, RegistrePurgesRepository registre,
                              Services services) {
        this.politiques = politiques;
        this.destruction = destruction;
        this.registre = registre;
        this.services = services;
    }

    public int traiter(PurgerCommande commande) {
        DureesRetention politique = politiques.charger(commande.locataire());
        Instant maintenant = services.horloge().maintenant();
        return Arrays.stream(CategorieRetention.values())
                .mapToInt(categorie -> politique.limite(categorie, maintenant).map(avant -> purger(politique, categorie, avant)).orElse(0))
                .sum();
    }

    private int purger(DureesRetention politique, CategorieRetention categorie, Instant avant) {
        int detruites = destruction.detruire(politique.locataire(), categorie.name(), avant, LOT);
        if (detruites > 0) {
            registre.consigner(new Purge(new PurgeId(services.generateur().nouveau()), politique.locataire(), categorie, avant, detruites,
                    services.horloge().maintenant()));
        }
        return detruites;
    }
}
