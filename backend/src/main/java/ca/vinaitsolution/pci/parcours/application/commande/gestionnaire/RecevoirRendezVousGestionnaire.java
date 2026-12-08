package ca.vinaitsolution.pci.parcours.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.commande.RecevoirRendezVousCommande;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousRecuVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.RendezVous;
import ca.vinaitsolution.pci.parcours.domaine.evenement.PorteurAttenduSignale;
import ca.vinaitsolution.pci.parcours.domaine.port.RendezVousRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Planification;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ReferenceRendezVous;
import ca.vinaitsolution.pci.parcours.domaine.valeur.RendezVousId;
import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;

import java.util.Optional;

/**
 * Reçoit un rendez-vous d'un système source (ST-51, CA-1, CA-3 à CA-5) : création ou nouvelle version du rendez-vous de même
 * référence, annulation ; puis, si l'appelant le demande, signalement du porteur attendu (une fois par version, rendez-vous prévu et
 * à venir), publié dans l'unité de travail du message. Rend vrai si le rendez-vous a changé. Après une fusion (ADR 0041), le survivant
 * reçu continue le rendez-vous de son dossier absorbé, qui le garde (même règle que les séjours, ADR 0047).
 */
public class RecevoirRendezVousGestionnaire {

    /** Jour de réception et publication du signalement. */
    public record Signalement(Horloge horloge, PublicateurEvenements publicateur) {
    }

    private final RendezVousRepository rendezVous;
    private final EquivalencesPatients equivalences;
    private final GenerateurIdentifiant generateur;
    private final Signalement signalement;

    public RecevoirRendezVousGestionnaire(RendezVousRepository rendezVous, EquivalencesPatients equivalences,
                                          GenerateurIdentifiant generateur, Signalement signalement) {
        this.rendezVous = rendezVous;
        this.equivalences = equivalences;
        this.generateur = generateur;
        this.signalement = signalement;
    }

    public boolean traiter(RecevoirRendezVousCommande commande) {
        LocataireId locataire = commande.locataire();
        RendezVousRecuVue recu = commande.rendezVous();
        ReferenceRendezVous reference = new ReferenceRendezVous(recu.source().systeme(), recu.source().identifiant());
        PatientRef patient = new PatientRef(recu.patientId());
        Planification planification = new Planification(recu.debut(), new InstallationRef(recu.installationId()), recu.clinique());
        Optional<RendezVous> connu = rendezVous.parReference(locataire, reference);
        if (connu.isEmpty()) {
            return !recu.estAnnule() && creer(locataire, new RendezVous.Origine(patient, reference), planification, recu.estASignaler());
        }
        RendezVous existant = connu.get();
        patient = rattache(locataire, existant, patient);
        boolean estModifie = recu.estAnnule() ? existant.annuler(patient) : existant.planifier(patient, planification);
        if (estModifie) {
            boolean estSignale = recu.estASignaler() && existant.signaler(signalement.horloge().aujourdhui());
            rendezVous.mettreAJour(existant);
            publierSi(estSignale, existant);
        }
        return estModifie;
    }

    private boolean creer(LocataireId locataire, RendezVous.Origine origine, Planification planification, boolean estASignaler) {
        RendezVous nouveau = RendezVous.planifier(new RendezVousId(generateur.nouveau()), locataire, origine, planification);
        boolean estSignale = estASignaler && nouveau.signaler(signalement.horloge().aujourdhui());
        rendezVous.ajouter(nouveau);
        publierSi(estSignale, nouveau);
        return true;
    }

    /** Le patient d'origine si le patient reçu l'a absorbé par une fusion (ou est lui) ; sinon le patient reçu, que le domaine refuse. */
    private PatientRef rattache(LocataireId locataire, RendezVous existant, PatientRef recu) {
        PatientRef origine = existant.origine().patient();
        boolean estReuni = equivalences.dossiersReunis(locataire, recu.valeur().toString()).contains(origine.valeur().toString());
        return estReuni ? origine : recu;
    }

    /** Publié après la sauvegarde, dans la même unité de travail : l'avis ne précède jamais le rendez-vous qu'il annonce. */
    private void publierSi(boolean estSignale, RendezVous signale) {
        if (estSignale) {
            signalement.publicateur().publier(new PorteurAttenduSignale(signale.locataire(), signale.id().valeur()));
        }
    }
}
