package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.domaine.entite.Connecteur;
import ca.vinaitsolution.pci.integration.domaine.exception.EvenementNonPrisEnCharge;
import ca.vinaitsolution.pci.integration.domaine.exception.UniteInconnue;
import ca.vinaitsolution.pci.integration.domaine.valeur.ContexteCliniqueTransmis;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageAdt;
import ca.vinaitsolution.pci.integration.domaine.valeur.StatutMessage;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.parcours.application.port.EnregistrementParcours;
import ca.vinaitsolution.pci.parcours.application.vue.AdmissionVue;
import ca.vinaitsolution.pci.parcours.application.vue.AnnulationVue;
import ca.vinaitsolution.pci.parcours.application.vue.CompletionVue;
import ca.vinaitsolution.pci.parcours.application.vue.PassageVue;

import java.util.Optional;

/**
 * Applique un événement ADT (ST-01, règles 3, 4, 7 ; ST-04 : annulations A12, A13) par les ports publiés des modules organisation, patient et parcours.
 * L'unité est résolue avant toute écriture (une unité inconnue n'enregistre rien) ; le patient est rapproché par empreinte
 * et créé s'il est inconnu ; une ambiguïté n'est jamais résolue d'office. Les fusions (A40) ont leur traitement (ST-38). Le décès
 * transmis (ST-34) est signalé au module mortalite après A01, A02, A03 et A08 ; une annulation ne le retire pas.
 */
public class TraitementAdtGestionnaire {

    private final RepertoireInstallations installations;
    private final RapprochementPatientGestionnaire rapprochement;
    private final EnregistrementParcours parcours;
    private final TraitementDecesGestionnaire deces;

    public TraitementAdtGestionnaire(RepertoireInstallations installations, RapprochementPatientGestionnaire rapprochement,
                                     EnregistrementParcours parcours, TraitementDecesGestionnaire deces) {
        this.installations = installations;
        this.rapprochement = rapprochement;
        this.parcours = parcours;
        this.deces = deces;
    }

    public StatutMessage appliquer(Connecteur connecteur, MessageAdt message) {
        LocataireId locataire = connecteur.locataire();
        MessageAdt.Visite visite = message.visite();
        String installation = connecteur.installationDe(visite.etablissement(), code -> installations.installationDeCode(locataire, code)
                .map(InstallationVue::id)).toString();
        switch (message.evenement()) {
            case "A01", "A04" -> {
                String unite = unite(locataire, installation, visite);
                parcours.admettre(locataire, new AdmissionVue(rapprochement.rapprocher(connecteur, message.patient()),
                        installation, visite.numero(), unite, visite.moment(), new AdmissionVue.Profil(connecteur.parametres().systemeSource(),
                        message.patient().sexe(), message.patient().naissance())));
                completer(connecteur, installation, visite);
                deces.signaler(connecteur, installation, message);
            }
            case "A02", "A06", "A07" -> {
                parcours.passer(locataire, new PassageVue(installation, visite.numero(),
                        Optional.of(unite(locataire, installation, visite)), visite.moment()));
                completer(connecteur, installation, visite);
                deces.signaler(connecteur, installation, message);
            }
            case "A03" -> {
                parcours.passer(locataire, new PassageVue(installation, visite.numero(), Optional.empty(), visite.moment()));
                deces.signaler(connecteur, installation, message);
            }
            case "A12" -> parcours.annuler(locataire, new AnnulationVue(installation, visite.numero(), "TRANSFERT",
                    visite.moment()));
            case "A13" -> parcours.annuler(locataire, new AnnulationVue(installation, visite.numero(), "SORTIE",
                    visite.moment()));
            case "A08" -> {
                boolean estComplete = !visite.contexte().estVide() && completer(connecteur, installation, visite);
                boolean estDecesModifie = deces.signaler(connecteur, installation, message);
                return estComplete || estDecesModifie ? StatutMessage.TRAITE : StatutMessage.SANS_EFFET;
            }
            default -> throw new EvenementNonPrisEnCharge();
        }
        return StatutMessage.TRAITE;
    }

    /** ST-16 a, ST-33 : contexte clinique et type d'admission, codes du système source du connecteur ; sans contexte, rien n'est transmis. */
    private boolean completer(Connecteur connecteur, String installation, MessageAdt.Visite visite) {
        ContexteCliniqueTransmis contexte = visite.contexte();
        if (contexte.estVide()) {
            return false;
        }
        return parcours.completer(connecteur.locataire(), new CompletionVue(installation, visite.numero(),
                connecteur.parametres().systemeSource(), new CompletionVue.Clinique(
                contexte.medecinTraitant().map(medecin -> new CompletionVue.Medecin(medecin.code(), medecin.nom())), contexte.specialite(),
                contexte.raisonAdmission(), contexte.diagnostic().map(diagnostic -> new CompletionVue.Diagnostic(diagnostic.code(),
                diagnostic.libelle(), diagnostic.systeme())), contexte.typeAdmission())));
    }

    private String unite(LocataireId locataire, String installation, MessageAdt.Visite visite) {
        return visite.unite().flatMap(code -> installations.unite(locataire, installation, code))
                .map(unite -> unite.id().toString()).orElseThrow(UniteInconnue::new);
    }
}
