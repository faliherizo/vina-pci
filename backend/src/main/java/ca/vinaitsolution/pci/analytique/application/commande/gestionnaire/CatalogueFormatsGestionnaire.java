package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.analytique.application.port.FormatExport;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;

import java.util.List;
import java.util.Optional;

/** Choix de la stratégie d'export (règle 3) parmi celles enregistrées ; format absent ou inconnu : 400 sur {@code format}. */
public class CatalogueFormatsGestionnaire {

    static final String FORMAT_INCONNU = "analytique.export.format-inconnu";

    private final List<FormatExport> formats;

    public CatalogueFormatsGestionnaire(List<FormatExport> formats) {
        this.formats = List.copyOf(formats);
    }

    public FormatExport format(Optional<String> demande) {
        Optional<FormatFichier> format = demande.flatMap(FormatFichier::parNom);
        return formats.stream().filter(candidat -> format.filter(candidat.format()::equals).isPresent()).findFirst()
                .orElseThrow(() -> ValidationEchouee.surLeChamp("format", FORMAT_INCONNU));
    }
}
