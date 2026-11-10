package ca.vinaitsolution.pci.patient.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementIdentifiants;
import ca.vinaitsolution.pci.patient.application.port.IdentifiantProtegeLecture;
import ca.vinaitsolution.pci.patient.application.port.TypesIdentifiantPatient;
import ca.vinaitsolution.pci.patient.application.requete.DemasquerIdentifiantRequete;
import ca.vinaitsolution.pci.patient.application.vue.IdentifiantProtegeVue;
import ca.vinaitsolution.pci.patient.application.vue.TypeIdentifiantPatientVue;
import ca.vinaitsolution.pci.patient.application.vue.ValeurDemasqueeVue;
import ca.vinaitsolution.pci.patient.domaine.evenement.IdentifiantDemasque;
import ca.vinaitsolution.pci.patient.domaine.valeur.MotifConsultation;

import java.util.Optional;

/**
 * Démasquage d'un identifiant (EF-026). Ordre voulu : vérifier le motif, consigner (événement synchrone vers le module audit),
 * puis seulement déchiffrer et rendre. Un type introuvable est traité comme exigeant un motif (échec fermé).
 */
public class DemasquerIdentifiantGestionnaire {

    static final String MOTIF_REQUIS = "patient.demasquage.motif-requis";

    private final IdentifiantProtegeLecture identifiants;
    private final TypesIdentifiantPatient types;
    private final ChiffrementIdentifiants chiffrement;
    private final PublicateurEvenements evenements;

    public DemasquerIdentifiantGestionnaire(IdentifiantProtegeLecture identifiants, TypesIdentifiantPatient types,
                                            ChiffrementIdentifiants chiffrement, PublicateurEvenements evenements) {
        this.identifiants = identifiants;
        this.types = types;
        this.chiffrement = chiffrement;
        this.evenements = evenements;
    }

    public Optional<ValeurDemasqueeVue> traiter(DemasquerIdentifiantRequete requete) {
        return identifiants.lire(requete.locataire(), requete.cible().patient(), requete.cible().identifiant())
                .map(identifiant -> demasquer(requete, identifiant));
    }

    private ValeurDemasqueeVue demasquer(DemasquerIdentifiantRequete requete, IdentifiantProtegeVue identifiant) {
        boolean exigeMotif = types.type(requete.locataire(), identifiant.type())
                .map(TypeIdentifiantPatientVue::exigeMotifDemasquage)
                .orElse(true);
        Optional<MotifConsultation> motif = requete.motif().filter(texte -> !texte.isBlank())
                .map(MotifConsultation::new);
        if (exigeMotif && motif.isEmpty()) {
            throw ValidationEchouee.surLeChamp("motif", MOTIF_REQUIS);
        }
        evenements.publier(new IdentifiantDemasque(requete.locataire(), requete.acteur(),
                requete.cible().patient().valeur(), requete.cible().identifiant().valeur(),
                motif.map(MotifConsultation::texte)));
        return new ValeurDemasqueeVue(chiffrement.dechiffrer(requete.locataire(), identifiant.type(),
                identifiant.valeur()));
    }
}
