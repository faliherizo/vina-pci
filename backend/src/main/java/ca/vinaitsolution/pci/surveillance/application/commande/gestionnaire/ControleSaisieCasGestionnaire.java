package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.SaisieCasVue;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PermissionSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Contrôle d'une saisie de cas (ST-02, règles 7 et 8) : programme en vigueur du catalogue désigné, installation active dans la
 * portée de déclaration, date de début non future. Toutes les erreurs de champ sont rendues ensemble.
 */
public class ControleSaisieCasGestionnaire {

    static final String PROGRAMME_REQUIS = "surveillance.cas.programme-requis";
    static final String PROGRAMME_INCONNU = "surveillance.cas.programme-inconnu";
    static final String INSTALLATION_REQUISE = "surveillance.cas.installation-requise";
    static final String INSTALLATION_INCONNUE = "surveillance.cas.installation-inconnue";
    static final String DEBUT_REQUIS = "surveillance.cas.debut-requis";
    static final String DEBUT_FUTUR = "surveillance.cas.debut-futur";

    private final ParametresSurveillanceRepository parametres;
    private final ValeursDesigneesGestionnaire valeurs;
    private final ContexteCasGestionnaire contexte;
    private final Horloge horloge;

    public ControleSaisieCasGestionnaire(ParametresSurveillanceRepository parametres, ValeursDesigneesGestionnaire valeurs,
                                         ContexteCasGestionnaire contexte, Horloge horloge) {
        this.parametres = parametres;
        this.valeurs = valeurs;
        this.contexte = contexte;
        this.horloge = horloge;
    }

    public ConstatCas constat(LocataireId locataire, SaisieCasVue saisie) {
        List<ErreurChamp> erreurs = Stream.of(erreurProgramme(locataire, saisie), erreurInstallation(locataire, saisie),
                erreurDebut(saisie)).flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        return new ConstatCas(new ValeurRef(saisie.programme().orElseThrow()),
                Optional.of(new InstallationRef(saisie.installation().orElseThrow())), saisie.debut().orElseThrow());
    }

    private Optional<ErreurChamp> erreurProgramme(LocataireId locataire, SaisieCasVue saisie) {
        if (saisie.programme().isEmpty()) {
            return Optional.of(new ErreurChamp("programmeId", PROGRAMME_REQUIS));
        }
        boolean estEnVigueur = valeurs.enVigueur(locataire, parametres.charger(locataire).programmes())
                .contains(saisie.programme().get());
        return estEnVigueur ? Optional.empty() : Optional.of(new ErreurChamp("programmeId", PROGRAMME_INCONNU));
    }

    private Optional<ErreurChamp> erreurInstallation(LocataireId locataire, SaisieCasVue saisie) {
        if (saisie.installation().isEmpty()) {
            return Optional.of(new ErreurChamp("installationId", INSTALLATION_REQUISE));
        }
        return contexte.estAdmise(locataire, saisie.installation().get(), PermissionSurveillance.DECLARER)
                ? Optional.empty() : Optional.of(new ErreurChamp("installationId", INSTALLATION_INCONNUE));
    }

    private Optional<ErreurChamp> erreurDebut(SaisieCasVue saisie) {
        if (saisie.debut().isEmpty()) {
            return Optional.of(new ErreurChamp("debut", DEBUT_REQUIS));
        }
        return saisie.debut().get().isAfter(horloge.aujourdhui())
                ? Optional.of(new ErreurChamp("debut", DEBUT_FUTUR)) : Optional.empty();
    }
}
