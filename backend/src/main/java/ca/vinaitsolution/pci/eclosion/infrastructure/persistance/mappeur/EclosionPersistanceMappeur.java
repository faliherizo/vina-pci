package ca.vinaitsolution.pci.eclosion.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionVue;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Cloture;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.EclosionId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.NumeroEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Rattachement;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.RegleSignal;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ReglesSignal;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Signature;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.SystemeSource;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa.EclosionJpa;
import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa.ParametresEclosionJpa;
import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa.RattachementJpa;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/** Agrégats du module eclosion ⇄ entités JPA ; règles de signal en JSON typé ; vue du registre (ST-06). */
@Component
public class EclosionPersistanceMappeur {

    private static final TypeReference<List<RegleJson>> REGLES = new TypeReference<>() {
    };

    private final JsonMapper json;

    record RegleJson(UUID programme, int seuil, int fenetreJours) {
    }

    public EclosionPersistanceMappeur(JsonMapper json) {
        this.json = json;
    }

    public static Eclosion eclosion(EclosionJpa jpa) {
        return new Eclosion(new Eclosion.Identite(new EclosionId(jpa.id()), new LocataireId(jpa.locataireId())),
                new Eclosion.Ouverture(new NumeroEclosion(jpa.numero()), new ValeurRef(jpa.categorieId()),
                        Optional.ofNullable(jpa.agentId()).map(ValeurRef::new), jpa.debut(),
                        new Signature(new Acteur(jpa.ouvertePar()), jpa.ouverteLe()),
                        Optional.ofNullable(jpa.reprisDe()).map(SystemeSource::new)),
                new Eclosion.Perimetre(jpa.lieux().stream().map(InstallationRef::new).collect(Collectors.toSet()),
                        jpa.mesures().stream().map(ValeurRef::new).collect(Collectors.toSet())),
                new Eclosion.Suivi(jpa.rattachements().stream().map(EclosionPersistanceMappeur::rattachement).toList(),
                        Optional.ofNullable(jpa.fin()).map(fin -> new Cloture(fin, new Signature(new Acteur(jpa.clotureePar()),
                                jpa.clotureeLe()))), jpa.version()));
    }

    public static EclosionVue vue(EclosionJpa jpa) {
        return new EclosionVue(jpa.id(), jpa.numero(), new EclosionVue.Classement(jpa.categorieId(),
                Optional.ofNullable(jpa.agentId())), new EclosionVue.Periode(jpa.debut(), Optional.ofNullable(jpa.fin())),
                jpa.lieux().stream().sorted().toList(), jpa.rattachements().size());
    }

    private static Rattachement rattachement(RattachementJpa.Colonnes colonnes) {
        return new Rattachement(new CasRef(colonnes.casId()), colonnes.justification(),
                new Signature(new Acteur(colonnes.rattachePar()), colonnes.rattacheLe()));
    }

    public ParametresEclosion parametres(LocataireId locataire, ParametresEclosionJpa jpa) {
        ParametresEclosionJpa.Colonnes colonnes = jpa.colonnes();
        return new ParametresEclosion(locataire, new ParametresEclosion.Designation(catalogue(colonnes.categories()),
                catalogue(colonnes.agents()), catalogue(colonnes.mesures()), catalogue(colonnes.programmes())),
                new ReglesSignal(json.readValue(colonnes.reglesSignal(), REGLES).stream()
                        .map(regle -> new RegleSignal(new ValeurRef(regle.programme()), regle.seuil(), regle.fenetreJours())).toList()));
    }

    public ParametresEclosionJpa versJpa(ParametresEclosion parametres) {
        ParametresEclosion.Designation designation = parametres.designation();
        return new ParametresEclosionJpa(parametres.locataire().valeur(), new ParametresEclosionJpa.Colonnes(
                valeur(designation.categories()), valeur(designation.agents()), valeur(designation.mesures()),
                valeur(designation.programmes()), json.writeValueAsString(parametres.regles().regles().stream()
                .map(regle -> new RegleJson(regle.programme().valeur(), regle.seuil(), regle.fenetreJours()))
                .sorted(Comparator.comparing(RegleJson::programme)).toList())));
    }

    private static Optional<CatalogueRef> catalogue(UUID valeur) {
        return Optional.ofNullable(valeur).map(CatalogueRef::new);
    }

    private static UUID valeur(Optional<CatalogueRef> catalogue) {
        return catalogue.map(CatalogueRef::valeur).orElse(null);
    }
}
