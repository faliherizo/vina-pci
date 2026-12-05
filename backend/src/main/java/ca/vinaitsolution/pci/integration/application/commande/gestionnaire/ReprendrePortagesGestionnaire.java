package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.alerte.application.port.RepriseDePortages;
import ca.vinaitsolution.pci.alerte.application.vue.IssueReprisePortageVue;
import ca.vinaitsolution.pci.alerte.application.vue.PortageReprisVue;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ExceptionMetier;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.commande.ReprendrePortagesCommande;
import ca.vinaitsolution.pci.integration.application.mappeur.DescriptionRepriseMappeur;
import ca.vinaitsolution.pci.integration.application.mappeur.RepriseMappeur;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.application.vue.SaisieRepriseVue;
import ca.vinaitsolution.pci.integration.domaine.entite.Reprise;
import ca.vinaitsolution.pci.integration.domaine.port.RepriseRepository;
import ca.vinaitsolution.pci.integration.domaine.service.LecturePortagesRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.BilanReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.IssueLigneReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LignePortageRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.NatureReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.RepriseId;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.referentiel.application.port.TypeIdentifiantLecture;
import ca.vinaitsolution.pci.referentiel.application.vue.TypeIdentifiantVue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Reprend les portages d'un fichier du système maison (ST-47, ADR 0050) : type d'identifiant actif et système source exigés, fichier
 * lu selon le gabarit ou la description du pilote, patient rapproché par le type d'identifiant (empreinte), portage confié au module
 * {@code alerte} par son port publié (une transaction par portage). Le rapport — volumes et lignes rejetées par numéro et code — est
 * conservé ; la valeur d'un identifiant n'en fait jamais partie.
 */
public class ReprendrePortagesGestionnaire {

    static final String TYPE_IDENTIFIANT_INCONNU = "integration.reprise.type-identifiant-inconnu";
    static final String SYSTEME_SOURCE_INVALIDE = "integration.reprise.systeme-source-invalide";
    static final String PATIENT_INTROUVABLE = "integration.reprise.patient-introuvable";
    static final String PATIENT_AMBIGU = "integration.reprise.patient-ambigu";
    private static final int LONGUEUR_SYSTEME = 30;

    private final Voisins voisins;
    private final RepriseRepository reprises;
    private final ChargerLotMigrationGestionnaire.Outils outils;

    /** Ports publiés des modules voisins : types d'identifiant, patients et portages. */
    public record Voisins(TypeIdentifiantLecture types, RepertoirePatients patients, RepriseDePortages portages) {
    }

    public ReprendrePortagesGestionnaire(Voisins voisins, RepriseRepository reprises, ChargerLotMigrationGestionnaire.Outils outils) {
        this.voisins = voisins;
        this.reprises = reprises;
        this.outils = outils;
    }

    public RepriseVue traiter(ReprendrePortagesCommande commande) {
        exigerProvenance(commande.locataire(), commande.saisie());
        DescriptionReprise description = DescriptionRepriseMappeur.description(commande.saisie().description());
        List<LignePortageRepris> lignes = LecturePortagesRepris.lire(commande.contenu(), description, outils.horloge().aujourdhui());
        List<IssueLigneReprise> issues = new ArrayList<>(lignes.size());
        for (LignePortageRepris ligne : lignes) {
            issues.add(switch (ligne) {
                case LignePortageRepris.Lue lue -> reprendre(commande, lue);
                case LignePortageRepris.HorsProfondeur hors -> IssueLigneReprise.de(hors.numero(), IssueLigneReprise.Sort.HORS_PROFONDEUR);
                case LignePortageRepris.Refusee refusee -> IssueLigneReprise.rejetee(refusee.numero(), refusee.motif());
            });
        }
        Reprise reprise = new Reprise(new RepriseId(outils.generateur().nouveau()), commande.locataire(), NatureReprise.PORTAGE,
                new Reprise.Chargement(outils.horloge().maintenant(), commande.auteur()), BilanReprise.de(issues));
        reprises.ajouter(reprise);
        return RepriseMappeur.vue(reprise.id().valeur(), reprise.nature(), reprise.chargement().le(), reprise.bilan().volumes());
    }

    private void exigerProvenance(LocataireId locataire, SaisieRepriseVue saisie) {
        List<ErreurChamp> erreurs = new ArrayList<>();
        boolean estTypeActif = Optional.ofNullable(saisie.typeIdentifiant()).filter(code -> !code.isBlank())
                .flatMap(code -> voisins.types().parCode(locataire, code)).filter(TypeIdentifiantVue::estActif).isPresent();
        if (!estTypeActif) {
            erreurs.add(new ErreurChamp("typeIdentifiant", TYPE_IDENTIFIANT_INCONNU));
        }
        String systeme = saisie.systemeSource();
        if (systeme == null || systeme.isBlank() || systeme.strip().length() > LONGUEUR_SYSTEME) {
            erreurs.add(new ErreurChamp("systemeSource", SYSTEME_SOURCE_INVALIDE));
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
    }

    private IssueLigneReprise reprendre(ReprendrePortagesCommande commande, LignePortageRepris.Lue lue) {
        List<String> patients = voisins.patients().rapprocher(commande.locataire(), commande.saisie().typeIdentifiant(), lue.identifiant());
        if (patients.isEmpty()) {
            return IssueLigneReprise.rejetee(lue.numero(), PATIENT_INTROUVABLE);
        }
        if (patients.size() > 1) {
            return IssueLigneReprise.rejetee(lue.numero(), PATIENT_AMBIGU);
        }
        PortageReprisVue portage = new PortageReprisVue(UUID.fromString(patients.getFirst()), new PortageReprisVue.Source(
                commande.saisie().systemeSource().strip(), lue.agent()), lue.debut(),
                lue.levee().map(levee -> new PortageReprisVue.Levee(levee.fin(), levee.motif())), commande.auteur());
        try {
            IssueReprisePortageVue issue = voisins.portages().reprendre(commande.locataire(), portage);
            return IssueLigneReprise.de(lue.numero(), issue.estDoublon() ? IssueLigneReprise.Sort.DOUBLON : IssueLigneReprise.Sort.REPRISE);
        } catch (ExceptionMetier refus) {
            return IssueLigneReprise.rejetee(lue.numero(), RecevoirMessageGestionnaire.motif(refus));
        }
    }
}
