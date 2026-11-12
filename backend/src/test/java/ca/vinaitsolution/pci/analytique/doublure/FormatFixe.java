package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.analytique.application.port.FormatExport;
import ca.vinaitsolution.pci.analytique.application.vue.TableauExportVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Stratégie d'export de test : consigne le tableau reçu et rend son titre en octets. */
public final class FormatFixe implements FormatExport {

    private final FormatFichier format;
    private final List<TableauExportVue> tableaux = new ArrayList<>();

    public FormatFixe(FormatFichier format) {
        this.format = format;
    }

    public List<TableauExportVue> tableaux() {
        return List.copyOf(tableaux);
    }

    @Override
    public FormatFichier format() {
        return format;
    }

    @Override
    public byte[] produire(TableauExportVue tableau) {
        tableaux.add(tableau);
        return tableau.titre().getBytes(StandardCharsets.UTF_8);
    }
}
