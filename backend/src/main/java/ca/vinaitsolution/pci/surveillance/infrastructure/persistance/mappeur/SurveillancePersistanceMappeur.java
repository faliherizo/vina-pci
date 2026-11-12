package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CritereSaisiVue;
import ca.vinaitsolution.pci.surveillance.application.vue.DefinitionVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CodeDefinition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Critere;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Criteres;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Libelles;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.TypeCritere;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Version;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.CasCandidatJpa;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.DefinitionJpa;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.VersionDefinitionJpa;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Agrégat Definition ⇄ entités JPA. Les critères sont stockés en JSON typé : un type fermé et ses paramètres, relus vers les
 * types du domaine sans aucune interprétation d'expression (ADR de ST-03).
 */
@Component
public class SurveillancePersistanceMappeur {

    private static final TypeReference<List<CritereJson>> CRITERES = new TypeReference<>() {
    };
    private static final TypeReference<Map<String, String>> LIBELLES = new TypeReference<>() {
    };

    private final JsonMapper json;

    /** Forme stockée d'un critère : type, valeurs de catalogue triées, seuil en heures. */
    record CritereJson(String type, List<UUID> valeurs, Integer heures) {
    }

    public SurveillancePersistanceMappeur(JsonMapper json) {
        this.json = json;
    }

    public DefinitionJpa versJpa(Definition definition) {
        UUID locataire = definition.locataire().valeur();
        return new DefinitionJpa(new DefinitionJpa.Entete(definition.id().valeur(), locataire,
                definition.identite().code().valeur(), json.writeValueAsString(definition.identite().libelles().parLangue()),
                definition.identite().programme().valeur(), definition.versions().stream().anyMatch(Version::estPubliee)),
                definition.versions().stream().map(version -> new VersionDefinitionJpa(locataire,
                        new VersionDefinitionJpa.Contenu(version.numero(), json.writeValueAsString(stockes(version.criteres())),
                                version.auteur().sujet()),
                        new VersionDefinitionJpa.Publication(version.publication().map(Version.Publication::effetDu).orElse(null),
                                version.publication().map(publiee -> publiee.approbateur().sujet()).orElse(null)))).toList());
    }

    public Definition definition(DefinitionJpa jpa) {
        return new Definition(new DefinitionId(jpa.id()), new LocataireId(jpa.locataireId()), new Definition.Identite(
                new CodeDefinition(jpa.code()), new Libelles(json.readValue(jpa.libelles(), LIBELLES)), new ValeurRef(jpa.programmeId())),
                jpa.versions().stream().map(this::version).toList());
    }

    public DefinitionVue vue(DefinitionJpa jpa) {
        return new DefinitionVue(jpa.id(), jpa.code(), json.readValue(jpa.libelles(), LIBELLES), jpa.programmeId(),
                jpa.versions().stream().map(version -> new DefinitionVue.VersionVue(version.numero(),
                        lus(version.criteres()).stream().map(critere -> new CritereSaisiVue(critere.type(), critere.valeurs(),
                                Optional.ofNullable(critere.heures()))).toList(), version.auteur(),
                        Optional.ofNullable(version.effetDu()), Optional.ofNullable(version.approbateur()))).toList());
    }

    public static CasVue cas(CasCandidatJpa jpa) {
        return new CasVue(jpa.id(), jpa.patientId(), Optional.ofNullable(jpa.installationId()),
                new CasVue.Origine(jpa.definitionId(), jpa.numeroVersion(), jpa.resultatId()), jpa.detecteLe());
    }

    private Version version(VersionDefinitionJpa jpa) {
        return new Version(jpa.numero(), new Criteres(lus(jpa.criteres()).stream().map(SurveillancePersistanceMappeur::critere)
                .toList()), new Acteur(jpa.auteur()), Optional.ofNullable(jpa.effetDu())
                .map(effet -> new Version.Publication(effet, new Acteur(jpa.approbateur()))));
    }

    private List<CritereJson> lus(String texte) {
        return json.readValue(texte, CRITERES);
    }

    private static Critere critere(CritereJson stocke) {
        return switch (TypeCritere.valueOf(stocke.type())) {
            case ORGANISME -> new Critere.Organisme(valeurs(stocke));
            case SPECIMEN -> new Critere.Specimen(valeurs(stocke));
            case DELAI_ADMISSION -> new Critere.DelaiAdmission(stocke.heures());
        };
    }

    private static Set<ValeurRef> valeurs(CritereJson stocke) {
        return stocke.valeurs().stream().map(ValeurRef::new).collect(Collectors.toSet());
    }

    private static List<CritereJson> stockes(Criteres criteres) {
        return criteres.liste().stream().map(critere -> switch (critere) {
            case Critere.Organisme organisme -> new CritereJson(critere.type().name(), tries(organisme.organismes()), null);
            case Critere.Specimen specimen -> new CritereJson(critere.type().name(), tries(specimen.specimens()), null);
            case Critere.DelaiAdmission delai -> new CritereJson(critere.type().name(), List.of(), delai.heuresMinimum());
        }).toList();
    }

    private static List<UUID> tries(Set<ValeurRef> valeurs) {
        return valeurs.stream().map(ValeurRef::valeur).sorted(Comparator.naturalOrder()).toList();
    }
}
