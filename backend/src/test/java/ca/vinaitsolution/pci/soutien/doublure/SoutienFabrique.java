package ca.vinaitsolution.pci.soutien.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Auteur;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CheminEcran;
import ca.vinaitsolution.pci.soutien.domaine.valeur.ContenuBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.DescriptionBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Echeances;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Message;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Signalement;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TexteMessage;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TitreBillet;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/** Billets, messages et images de test ; aucune donnée réelle. */
public final class SoutienFabrique {

    /** Mardi 8 décembre 2026, 15 h UTC (10 h à Toronto). */
    public static final Instant CREE_LE = Instant.parse("2026-12-08T15:00:00Z");
    public static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3};
    public static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 4, 5};

    private SoutienFabrique() {
    }

    public static Billet billet(LocataireId locataire, Acteur demandeur) {
        return billet(locataire, demandeur, Priorite.P2, CREE_LE);
    }

    public static Billet billet(LocataireId locataire, Acteur demandeur, Priorite priorite, Instant creeLe) {
        ContenuBillet contenu = new ContenuBillet(new TitreBillet("La liste des cas ne s'affiche pas"),
                new DescriptionBillet("Page blanche après le filtre par unité."), new CheminEcran("/surveillance/cas"), false);
        Echeances echeances = new Echeances(creeLe.plus(Duration.ofHours(4)), creeLe.plus(Duration.ofDays(1)));
        return Billet.ouvrir(new BilletId(UUID.randomUUID()), new Signalement(locataire, demandeur, contenu, creeLe), priorite,
                echeances);
    }

    public static Message message(Auteur auteur, Instant le) {
        return new Message(UUID.randomUUID(), auteur, new TexteMessage("Merci, nous regardons."), le);
    }

    public static Acteur demandeur() {
        return new Acteur("demandeur-" + UUID.randomUUID());
    }
}
