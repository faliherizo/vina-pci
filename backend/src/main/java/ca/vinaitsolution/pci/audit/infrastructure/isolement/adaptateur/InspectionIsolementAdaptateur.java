package ca.vinaitsolution.pci.audit.infrastructure.isolement.adaptateur;

import ca.vinaitsolution.pci.audit.application.port.InspectionIsolement;
import ca.vinaitsolution.pci.audit.application.vue.TableIsolementVue;
import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.infrastructure.sgbd.CatalogueIsolement;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Isolement lu dans le catalogue du moteur avec le rôle applicatif lui-même (MT-09 c, règle 2) ; la lecture propre à chaque moteur
 * vit dans son dialecte (ADR 0039), bornée à {@link CatalogueIsolement#MAXIMUM} tables.
 */
@Component
public class InspectionIsolementAdaptateur implements InspectionIsolement {

    private final CatalogueIsolement catalogue;

    public InspectionIsolementAdaptateur(CatalogueIsolement catalogue) {
        this.catalogue = catalogue;
    }

    @Override
    @ReferentielBorne
    public List<TableIsolementVue> tables() {
        return catalogue.tables().stream().map(table -> new TableIsolementVue(table.nom(), table.active(), table.forcee(),
                table.politique(), table.suppression())).toList();
    }

    @Override
    public boolean roleContourneLaRls() {
        return catalogue.roleContourne();
    }
}
