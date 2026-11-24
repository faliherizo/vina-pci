package ca.vinaitsolution.pci.evenement.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.application.validator.ErreursValidation;
import ca.vinaitsolution.pci.evenement.application.critere.CriteresRapportEvenements;
import ca.vinaitsolution.pci.evenement.application.port.MesureEvenements;
import ca.vinaitsolution.pci.evenement.application.requete.RapporterEvenementsRequete;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementRapporteVue;
import ca.vinaitsolution.pci.evenement.application.vue.RapportEvenementsVue;
import ca.vinaitsolution.pci.evenement.domaine.valeur.PermissionEvenement;

import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Rapport des événements d'un formulaire (ST-19, règles 1 et 2) : formulaire, champ et installation requis, période d'au plus 366 jours ;
 * installation hors de la portée de l'utilisateur : aucun rapport (rien ne révèle ses événements).
 */
public class RapporterEvenementsGestionnaire {

    static final String REQUIS = "evenement.rapport.requis";
    static final String PERIODE_INVALIDE = "evenement.rapport.periode-invalide";
    /** Format d'un code de champ de formulaire (MT-06 b) : borne aussi la longueur du paramètre reçu. */
    private static final Pattern CODE_CHAMP = Pattern.compile("[a-z0-9-]{1,40}");
    static final long JOURS_MAXIMUM = 366;

    private final MesureEvenements mesure;
    private final PorteeUtilisateur portee;

    public RapporterEvenementsGestionnaire(MesureEvenements mesure, PorteeUtilisateur portee) {
        this.mesure = mesure;
        this.portee = portee;
    }

    public Optional<RapportEvenementsVue> traiter(RapporterEvenementsRequete requete) {
        valider(requete);
        if (!portee.autorise(PermissionEvenement.LIRE.code(), requete.installation().toString())) {
            return Optional.empty();
        }
        CriteresRapportEvenements criteres = new CriteresRapportEvenements(requete.formulaire(), requete.champ().trim(), requete.installation(),
                requete.debut(), requete.fin(), requete.pagination());
        Page<EvenementRapporteVue> detail = mesure.detail(requete.locataire(), criteres);
        return Optional.of(new RapportEvenementsVue(detail.total(), mesure.repartition(requete.locataire(), criteres), detail));
    }

    private static void valider(RapporterEvenementsRequete requete) {
        ErreursValidation erreurs = new ErreursValidation();
        if (requete.formulaire() == null) {
            erreurs.ajouter("formulaireId", REQUIS);
        }
        if (requete.champ() == null || !CODE_CHAMP.matcher(requete.champ().trim()).matches()) {
            erreurs.ajouter("champ", REQUIS);
        }
        if (requete.installation() == null) {
            erreurs.ajouter("installationId", REQUIS);
        }
        if (requete.debut() == null || requete.fin() == null || requete.fin().isBefore(requete.debut())
                || ChronoUnit.DAYS.between(requete.debut(), requete.fin()) >= JOURS_MAXIMUM) {
            erreurs.ajouter("periode", PERIODE_INVALIDE);
        }
        erreurs.verifier();
    }
}
