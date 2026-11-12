package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.CatalogueFormatsGestionnaire;
import ca.vinaitsolution.pci.analytique.application.port.FormatExport;
import ca.vinaitsolution.pci.analytique.application.requete.ExporterResultatRequete;
import ca.vinaitsolution.pci.analytique.application.vue.FichierExportVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.TableauExportVue;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;

import java.util.List;
import java.util.Optional;

/** Export d'un résultat d'indicateur (ST-08, EF-009) : agrégé, sans renseignement personnel ; même périmètre que le calcul. */
public class ExporterResultatGestionnaire {

    static final String TITRE = "analytique.export.titre.indicateur";
    static final List<String> ENTETES = List.of("analytique.export.colonne.indicateur", "analytique.export.colonne.version",
            "analytique.export.colonne.installation", "analytique.export.colonne.debut", "analytique.export.colonne.fin",
            "analytique.export.colonne.numerateur", "analytique.export.colonne.denominateur", "analytique.export.colonne.multiplicateur",
            "analytique.export.colonne.valeur");

    private final CalculerIndicateurGestionnaire calcul;
    private final CatalogueFormatsGestionnaire formats;
    private final RepertoireInstallations installations;

    public ExporterResultatGestionnaire(CalculerIndicateurGestionnaire calcul, CatalogueFormatsGestionnaire formats,
                                        RepertoireInstallations installations) {
        this.calcul = calcul;
        this.formats = formats;
        this.installations = installations;
    }

    public Optional<FichierExportVue> traiter(ExporterResultatRequete requete) {
        FormatExport format = formats.format(requete.format());
        return calcul.traiter(requete.calcul()).map(resultat -> new FichierExportVue("indicateur-" + resultat.indicateur().code() + "-"
                + resultat.debut() + "_" + resultat.fin(), format.format(), format.produire(tableau(requete, resultat))));
    }

    private TableauExportVue tableau(ExporterResultatRequete requete, ResultatIndicateurVue resultat) {
        String installation = installations.installation(requete.calcul().locataire(), resultat.installationId().toString())
                .map(InstallationVue::code).orElse(resultat.installationId().toString());
        ResultatIndicateurVue.Calcul chiffres = resultat.calcul();
        return new TableauExportVue(TITRE, ENTETES, List.of(List.of(resultat.indicateur().code() + " — "
                + resultat.indicateur().libelles().getOrDefault("fr-CA", ""), String.valueOf(resultat.indicateur().version()), installation,
                resultat.debut().toString(), resultat.fin().toString(), String.valueOf(chiffres.numerateur()),
                String.valueOf(chiffres.denominateur()), String.valueOf(resultat.indicateur().formule().multiplicateur()),
                chiffres.valeur().map(Object::toString).orElse(""))));
    }
}
