package ca.vinaitsolution.pci.parcours.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.application.validator.ErreursValidation;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresReadmission;
import ca.vinaitsolution.pci.parcours.application.port.MesureReadmissions;
import ca.vinaitsolution.pci.parcours.application.requete.CalculerReadmissionsRequete;
import ca.vinaitsolution.pci.parcours.application.vue.ReadmissionVue;
import ca.vinaitsolution.pci.parcours.application.vue.ReadmissionsVue;
import ca.vinaitsolution.pci.parcours.application.vue.TypeAdmissionVue;
import ca.vinaitsolution.pci.parcours.domaine.service.TauxReadmission;
import ca.vinaitsolution.pci.parcours.domaine.valeur.DelaiReadmission;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PermissionParcours;
import ca.vinaitsolution.pci.referentiel.application.port.DesignationsCatalogues;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Taux de réadmission d'une installation (ST-18, règles 1 et 2) : période de sortie d'au plus 366 jours, délai de 1 à 365 jours ;
 * installation hors de la portée de l'utilisateur : aucun résultat (rien ne révèle ses séjours). Réadmissions programmées exclues (ST-33) :
 * un type d'admission reçu est programmé s'il a une correspondance en vigueur vers le catalogue que le tenant désigne pour le rôle
 * {@code parcours.admission-programmee} ; sans catalogue désigné, sans type ou sans correspondance, l'admission est comptée.
 */
public class CalculerReadmissionsGestionnaire {

    static final String PERIODE_INVALIDE = "parcours.readmissions.periode-invalide";
    static final String DELAI_INVALIDE = "parcours.readmissions.delai-invalide";
    static final long JOURS_MAXIMUM = 366;
    public static final String ROLE_ADMISSION_PROGRAMMEE = "parcours.admission-programmee";

    private final MesureReadmissions lecture;
    private final PorteeUtilisateur portee;
    private final DesignationsCatalogues designations;
    private final ValeursCatalogue catalogues;

    public CalculerReadmissionsGestionnaire(MesureReadmissions lecture, PorteeUtilisateur portee, DesignationsCatalogues designations,
                                            ValeursCatalogue catalogues) {
        this.lecture = lecture;
        this.portee = portee;
        this.designations = designations;
        this.catalogues = catalogues;
    }

    public Optional<ReadmissionsVue> traiter(CalculerReadmissionsRequete requete) {
        DelaiReadmission delai = DelaiReadmission.ouDefaut(requete.delaiJours());
        valider(requete, delai);
        if (!portee.autorise(PermissionParcours.LIRE.code(), requete.installation().toString())) {
            return Optional.empty();
        }
        CriteresReadmission criteres = new CriteresReadmission(requete.installation(), requete.debut(), requete.fin(), delai.jours(),
                requete.pagination(), programmees(requete.locataire()));
        long index = lecture.sejoursIndex(requete.locataire(), criteres);
        long readmissions = lecture.readmissions(requete.locataire(), criteres);
        Page<ReadmissionVue> detail = readmissions == 0
                ? new Page<>(List.of(), requete.pagination().page(), requete.pagination().taille(), 0)
                : lecture.detail(requete.locataire(), criteres).convertir(this::selonLaPortee);
        return Optional.of(new ReadmissionsVue(index, readmissions, TauxReadmission.pourcentage(index, readmissions), delai.jours(), detail));
    }

    /** Types d'admission reçus dans le tenant que sa correspondance traduit en admission programmée ; chacun résolu une fois. */
    private Set<TypeAdmissionVue> programmees(LocataireId locataire) {
        Optional<UUID> catalogue = designations.designe(locataire, ROLE_ADMISSION_PROGRAMMEE);
        if (catalogue.isEmpty()) {
            return Set.of();
        }
        return lecture.typesAdmission(locataire).stream()
                .filter(type -> catalogues.resoudre(locataire, catalogue.get().toString(), type.systeme(), type.code()).isPresent())
                .collect(Collectors.toUnmodifiableSet());
    }

    /** Réadmission dans une installation hors de la portée de l'utilisateur : comptée, mais sans son lieu (MT-07). */
    private ReadmissionVue selonLaPortee(ReadmissionVue readmission) {
        boolean estVisible = readmission.installationReadmission()
                .filter(installation -> portee.autorise(PermissionParcours.LIRE.code(), installation.toString())).isPresent();
        return estVisible ? readmission : readmission.masquee();
    }

    private static void valider(CalculerReadmissionsRequete requete, DelaiReadmission delai) {
        ErreursValidation erreurs = new ErreursValidation();
        if (requete.debut() == null || requete.fin() == null || requete.fin().isBefore(requete.debut())
                || ChronoUnit.DAYS.between(requete.debut(), requete.fin()) >= JOURS_MAXIMUM) {
            erreurs.ajouter("periode", PERIODE_INVALIDE);
        }
        if (!delai.estValide()) {
            erreurs.ajouter("delaiJours", DELAI_INVALIDE);
        }
        erreurs.verifier();
    }
}
