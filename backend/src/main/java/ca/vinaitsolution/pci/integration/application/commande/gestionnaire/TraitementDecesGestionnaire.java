package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.integration.domaine.entite.Connecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.DecesTransmis;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageAdt;
import ca.vinaitsolution.pci.mortalite.application.port.EnregistrementDeces;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesSignaleVue;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Signale au module mortalite le décès porté par un message ADT (ST-34, R-2) : patient et installation du séjour désigné par PV1-19
 * (aucun rapprochement d'identité de plus), système source du connecteur, date de sortie pour un A03. Sans champ de décès ou sans
 * séjour connu, rien n'est signalé ; le reste du message est traité comme avant.
 */
public class TraitementDecesGestionnaire {

    static final String SORTIE = "A03";

    private final RepertoireSejours sejours;
    private final EnregistrementDeces deces;

    public TraitementDecesGestionnaire(RepertoireSejours sejours, EnregistrementDeces deces) {
        this.sejours = sejours;
        this.deces = deces;
    }

    /** Vrai si le module mortalite a créé ou modifié un décès. */
    public boolean signaler(Connecteur connecteur, String installation, MessageAdt message) {
        DecesTransmis transmis = message.deces();
        if (transmis.estVide()) {
            return false;
        }
        Optional<LocalDate> sortie = SORTIE.equals(message.evenement()) ? Optional.of(message.visite().moment().toLocalDate()) : Optional.empty();
        return sejours.parNumero(connecteur.locataire(), installation, message.visite().numero())
                .map(sejour -> deces.signaler(connecteur.locataire(), new DecesSignaleVue(sejour.patientId(), sejour.installationId(),
                        connecteur.parametres().systemeSource(), new DecesSignaleVue.Signalement(transmis.date(), transmis.estIndique(),
                        transmis.disposition(), transmis.cause(), sortie))))
                .orElse(false);
    }
}
