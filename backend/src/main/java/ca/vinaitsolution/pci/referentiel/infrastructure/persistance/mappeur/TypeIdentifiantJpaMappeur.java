package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.enregistrement.TypeIdentifiantEnregistrement;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CatalogueJpa;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.TypeIdentifiantJpa;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

/** Entité JPA ⇄ enregistrement ; les libellés passent par Jackson. */
@Component
public class TypeIdentifiantJpaMappeur {

    private static final TypeReference<Map<String, String>> LIBELLES = new TypeReference<>() {
    };

    private final JsonMapper json;

    public TypeIdentifiantJpaMappeur(JsonMapper json) {
        this.json = json;
    }

    public TypeIdentifiantJpa jpa(TypeIdentifiantEnregistrement ligne) {
        TypeIdentifiantJpa type = new TypeIdentifiantJpa(new CatalogueJpa.Cle(ligne.locataireId(), ligne.id()),
                new TypeIdentifiantJpa.Definition(ligne.code(), json.writeValueAsString(ligne.libelles()), ligne.portee(),
                        ligne.algorithmeValidation(), ligne.parametreValidation(), ligne.sensibilite(), ligne.caracteresVisibles(),
                        ligne.estUnique(), ligne.exigeMotifDemasquage()));
        type.activer(ligne.estActif(), ligne.justificationActivation());
        return type;
    }

    public TypeIdentifiantEnregistrement enregistrement(TypeIdentifiantJpa type) {
        TypeIdentifiantJpa.Definition definition = type.definition();
        return new TypeIdentifiantEnregistrement(type.id(), type.locataireId(), definition.code(),
                json.readValue(definition.libelles(), LIBELLES), definition.portee(), definition.algorithmeValidation(),
                definition.parametreValidation(), definition.sensibilite(), definition.caracteresVisibles(), definition.estUnique(),
                definition.exigeMotifDemasquage(), type.estActif(), type.justificationActivation());
    }
}
