package ca.vinaitsolution.pci.analytique.application.port;

import ca.vinaitsolution.pci.analytique.application.vue.TableauExportVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;

/** Stratégie d'export (règle 3) : un adaptateur par format ; en ajouter un n'exige aucune modification des gestionnaires (OCP). */
public interface FormatExport {

    FormatFichier format();

    byte[] produire(TableauExportVue tableau);
}
