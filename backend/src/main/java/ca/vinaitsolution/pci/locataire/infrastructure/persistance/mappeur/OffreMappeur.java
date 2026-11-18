package ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.locataire.application.vue.OffreVue;
import ca.vinaitsolution.pci.locataire.domaine.entite.Offre;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeModule;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeOffre;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CompositionOffre;
import ca.vinaitsolution.pci.locataire.domaine.valeur.DefinitionOffre;
import ca.vinaitsolution.pci.locataire.domaine.valeur.NomOffre;
import ca.vinaitsolution.pci.locataire.domaine.valeur.OffreId;
import ca.vinaitsolution.pci.locataire.domaine.valeur.QuotaLicences;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.jpa.OffreJpa;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Offre ↔ enregistrement JPA ↔ vue ; codes de modules triés à l'écriture. */
public final class OffreMappeur {

    private OffreMappeur() {
    }

    public static OffreJpa enregistrement(Offre offre) {
        DefinitionOffre definition = offre.definition();
        QuotaLicences quota = definition.quota();
        return new OffreJpa(offre.id().valeur(), new OffreJpa.Designation(offre.code().valeur(), definition.nom().valeur()),
                new OffreJpa.Modules(codes(definition.composition().inclus()), codes(definition.composition().optionnels())),
                new OffreJpa.Licences(quota.incluses(), quota.plafond().orElse(null)));
    }

    public static Offre offre(OffreJpa jpa) {
        OffreJpa.Modules modules = jpa.modules();
        OffreJpa.Licences licences = jpa.licences();
        return new Offre(new OffreId(jpa.offreId()), new CodeOffre(jpa.code()), new DefinitionOffre(new NomOffre(jpa.nom()),
                new CompositionOffre(modules(modules.inclus()), modules(modules.optionnels())),
                new QuotaLicences(licences.incluses(), Optional.ofNullable(licences.plafond()))));
    }

    public static OffreVue vue(OffreJpa jpa) {
        OffreJpa.Modules modules = jpa.modules();
        OffreJpa.Licences licences = jpa.licences();
        return new OffreVue(jpa.offreId(), jpa.code(), jpa.nom(), List.of(modules.inclus()), List.of(modules.optionnels()),
                licences.incluses(), Optional.ofNullable(licences.plafond()));
    }

    private static String[] codes(Set<CodeModule> modules) {
        return modules.stream().map(CodeModule::valeur).sorted().toArray(String[]::new);
    }

    private static Set<CodeModule> modules(String[] codes) {
        return Arrays.stream(codes).map(CodeModule::new).collect(Collectors.toSet());
    }
}
