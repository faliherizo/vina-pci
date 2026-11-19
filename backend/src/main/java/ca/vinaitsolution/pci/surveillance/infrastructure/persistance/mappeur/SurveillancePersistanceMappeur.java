package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CritereSaisiVue;
import ca.vinaitsolution.pci.surveillance.application.vue.DefinitionVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ReglesWorkflow;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Transition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.WorkflowCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CodeDefinition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Critere;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Criteres;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Libelles;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.TypeCritere;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Version;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.DefinitionJpa;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.ParametresSurveillanceJpa;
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
 * Agrégats Definition et ParametresSurveillance ⇄ entités JPA. Les critères sont stockés en JSON typé : un type fermé et ses paramètres, relus vers les
 * types du domaine sans aucune interprétation d'expression (ADR de ST-03).
 */
@Component
public class SurveillancePersistanceMappeur {

    private static final TypeReference<List<CritereJson>> CRITERES = new TypeReference<>() {
    };
    private static final TypeReference<Map<String, String>> LIBELLES = new TypeReference<>() {
    };

    private final JsonMapper json;

    /** Forme stockée d'un critère : type, valeurs de catalogue triées, seuil en heures, délai depuis le retrait (exposition). */
    record CritereJson(String type, List<UUID> valeurs, Integer heures, Integer heuresRetrait) {
    }

    /** Forme stockée des règles du workflow : état initial et transitions triées. */
    record ReglesJson(UUID etatInitial, List<TransitionJson> transitions) {
    }

    record TransitionJson(UUID depart, UUID arrivee) {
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
                                Optional.ofNullable(critere.heures()), Optional.ofNullable(critere.heuresRetrait()))).toList(),
                        version.auteur(),
                        Optional.ofNullable(version.effetDu()), Optional.ofNullable(version.approbateur()))).toList());
    }

    /** Paramètres ⇄ colonnes : catalogues désignés et règles du workflow en JSON typé (ST-02). */
    public ParametresSurveillanceJpa versJpa(ParametresSurveillance parametres) {
        WorkflowCas workflow = parametres.workflow();
        return new ParametresSurveillanceJpa(parametres.locataire().valeur(), new ParametresSurveillanceJpa.Colonnes(
                parametres.programmes().map(CatalogueRef::valeur).orElse(null), workflow.etats().map(CatalogueRef::valeur).orElse(null),
                workflow.motifs().map(CatalogueRef::valeur).orElse(null), workflow.regles().map(regles -> json.writeValueAsString(
                new ReglesJson(regles.etatInitial().valeur(), regles.transitions().stream()
                        .map(transition -> new TransitionJson(transition.depart().valeur(), transition.arrivee().valeur()))
                        .sorted(Comparator.comparing(TransitionJson::depart).thenComparing(TransitionJson::arrivee)).toList())))
                        .orElse(null))).avecSeuil(parametres.acquisition().seuilHeures().orElse(null));
    }

    public ParametresSurveillance parametres(LocataireId locataire, ParametresSurveillanceJpa jpa) {
        ParametresSurveillanceJpa.Colonnes colonnes = jpa.colonnes();
        ParametresSurveillance parametres = new ParametresSurveillance(locataire, catalogue(colonnes.catalogueProgrammesId()), new WorkflowCas(
                catalogue(colonnes.catalogueEtatsId()), catalogue(colonnes.catalogueMotifsId()),
                Optional.ofNullable(colonnes.reglesWorkflow()).map(texte -> json.readValue(texte, ReglesJson.class))
                        .map(lues -> new ReglesWorkflow(new ValeurRef(lues.etatInitial()), lues.transitions().stream()
                                .map(transition -> new Transition(new ValeurRef(transition.depart()),
                                        new ValeurRef(transition.arrivee()))).collect(Collectors.toSet())))));
        parametres.fixerSeuilNosocomial(Optional.ofNullable(jpa.seuilNosocomialHeures()));
        return parametres;
    }

    private static Optional<CatalogueRef> catalogue(UUID id) {
        return Optional.ofNullable(id).map(CatalogueRef::new);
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
            case EXPOSITION -> new Critere.Exposition(valeurs(stocke), stocke.heures(), stocke.heuresRetrait());
        };
    }

    private static Set<ValeurRef> valeurs(CritereJson stocke) {
        return stocke.valeurs().stream().map(ValeurRef::new).collect(Collectors.toSet());
    }

    private static List<CritereJson> stockes(Criteres criteres) {
        return criteres.liste().stream().map(critere -> switch (critere) {
            case Critere.Organisme organisme -> new CritereJson(critere.type().name(), tries(organisme.organismes()), null, null);
            case Critere.Specimen specimen -> new CritereJson(critere.type().name(), tries(specimen.specimens()), null, null);
            case Critere.DelaiAdmission delai -> new CritereJson(critere.type().name(), List.of(), delai.heuresMinimum(), null);
            case Critere.Exposition exposition -> new CritereJson(critere.type().name(), tries(exposition.types()),
                    exposition.heuresMinimum(), exposition.heuresDepuisRetrait());
        }).toList();
    }

    private static List<UUID> tries(Set<ValeurRef> valeurs) {
        return valeurs.stream().map(ValeurRef::valeur).sorted(Comparator.naturalOrder()).toList();
    }
}
