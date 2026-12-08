package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.alerte.application.port.StatutPorteur;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.domaine.entite.Connecteur;
import ca.vinaitsolution.pci.integration.domaine.exception.EvenementNonPrisEnCharge;
import ca.vinaitsolution.pci.integration.domaine.exception.PatientNonRapproche;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageRendezVous;
import ca.vinaitsolution.pci.integration.domaine.valeur.StatutMessage;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.parcours.application.port.EnregistrementRendezVous;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousRecuVue;
import ca.vinaitsolution.pci.precaution.application.port.StatutPrecautions;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

/**
 * Applique un message de rendez-vous eRDV (ST-51, réponse D-101, hypothèse de Q-116) : {@code S12} à {@code S15} seulement ;
 * patient rapproché par ses identifiants, jamais inscrit ; installation du connecteur ou de l'établissement AIL-3.4 (ST-30) ; pour
 * une création, un déplacement ou une modification, statut de porteur (ST-05) et de précautions (ST-04) du patient le jour de la
 * réception ; puis remise au module parcours. Traité si le rendez-vous a changé, sans effet sinon.
 */
public class TraitementRendezVousGestionnaire {

    static final String ANNULATION = "S15";
    static final Set<String> EVENEMENTS = Set.of("S12", "S13", "S14", ANNULATION);

    private final RepertoireInstallations installations;
    private final RapprochementPatientGestionnaire rapprochement;
    private final Statuts statuts;
    private final EnregistrementRendezVous rendezVous;

    /** Statuts publiés du patient (porteur, précautions) et horloge qui en fixe le jour. */
    public record Statuts(StatutPorteur porteur, StatutPrecautions precautions, Horloge horloge) {
    }

    public TraitementRendezVousGestionnaire(RepertoireInstallations installations, RapprochementPatientGestionnaire rapprochement,
                                            Statuts statuts, EnregistrementRendezVous rendezVous) {
        this.installations = installations;
        this.rapprochement = rapprochement;
        this.statuts = statuts;
        this.rendezVous = rendezVous;
    }

    public StatutMessage appliquer(Connecteur connecteur, MessageRendezVous message) {
        if (!EVENEMENTS.contains(message.evenement())) {
            throw new EvenementNonPrisEnCharge();
        }
        LocataireId locataire = connecteur.locataire();
        String patient = rapprochement.retrouver(connecteur, message.patient().identifiants()).orElseThrow(PatientNonRapproche::new);
        MessageRendezVous.RendezVousTransmis transmis = message.rendezVous();
        UUID installation = connecteur.installationDe(transmis.etablissement(),
                code -> installations.installationDeCode(locataire, code).map(InstallationVue::id));
        boolean estAnnule = ANNULATION.equals(message.evenement());
        boolean estModifie = rendezVous.recevoir(locataire, new RendezVousRecuVue(UUID.fromString(patient), installation,
                new RendezVousRecuVue.Source(connecteur.parametres().systemeSource(), transmis.identifiant()), transmis.debut(),
                transmis.clinique(), estAnnule, !estAnnule && estASignaler(locataire, patient)));
        return estModifie ? StatutMessage.TRAITE : StatutMessage.SANS_EFFET;
    }

    /** Porteur (portage actif) ou sous précautions additionnelles le jour de la réception. */
    private boolean estASignaler(LocataireId locataire, String patient) {
        LocalDate jour = statuts.horloge().aujourdhui();
        return !statuts.porteur().actifsLe(locataire, patient, jour).isEmpty()
                || statuts.precautions().estSousPrecautionsLe(locataire, patient, jour);
    }
}
