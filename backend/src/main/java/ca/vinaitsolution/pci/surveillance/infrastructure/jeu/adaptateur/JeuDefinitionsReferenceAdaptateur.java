package ca.vinaitsolution.pci.surveillance.infrastructure.jeu.adaptateur;

import ca.vinaitsolution.pci.surveillance.application.port.JeuDefinitionsReference;
import ca.vinaitsolution.pci.surveillance.application.vue.JeuReferenceVue;
import ca.vinaitsolution.pci.surveillance.infrastructure.proprietes.ProprietesJeuReference;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Jeu de définitions de référence lu une fois, au démarrage, depuis son emplacement (ST-31, R-1). Un jeu illisible empêche le
 * démarrage : mieux vaut un refus franc qu'un jeu partiel importé dans les tenants.
 */
@Component
public class JeuDefinitionsReferenceAdaptateur implements JeuDefinitionsReference {

    private final Optional<JeuReferenceVue> jeu;

    public JeuDefinitionsReferenceAdaptateur(ProprietesJeuReference proprietes, ResourceLoader ressources, JsonMapper json) {
        this.jeu = proprietes.emplacement().isEmpty() ? Optional.empty()
                : Optional.of(lire(ressources, proprietes.emplacement(), json));
    }

    @Override
    public Optional<JeuReferenceVue> courant() {
        return jeu;
    }

    private static JeuReferenceVue lire(ResourceLoader ressources, String emplacement, JsonMapper json) {
        try (InputStream flux = ressources.getResource(emplacement).getInputStream()) {
            return json.readValue(flux, JeuDto.class).versVue();
        } catch (IOException erreur) {
            throw new UncheckedIOException("Jeu de définitions de référence illisible : " + emplacement, erreur);
        }
    }

    /** Format de la ressource : révision et définitions ; champs absents tolérés seulement pour les seuils. */
    record JeuDto(String avertissement, String revision, List<DefinitionDto> definitions) {
        JeuReferenceVue versVue() {
            return new JeuReferenceVue(revision, definitions.stream().map(DefinitionDto::versVue).toList());
        }
    }

    record DefinitionDto(String code, Map<String, String> libelles, String programme, List<CritereDto> criteres) {
        JeuReferenceVue.Definition versVue() {
            return new JeuReferenceVue.Definition(code, libelles, programme, criteres.stream().map(CritereDto::versVue).toList());
        }
    }

    record CritereDto(String type, List<String> codes, Integer heures, Integer heuresRetrait) {
        JeuReferenceVue.Critere versVue() {
            return new JeuReferenceVue.Critere(type, codes == null ? List.of() : codes, Optional.ofNullable(heures),
                    Optional.ofNullable(heuresRetrait));
        }
    }
}
