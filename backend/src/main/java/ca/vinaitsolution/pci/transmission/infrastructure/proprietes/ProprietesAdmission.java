package ca.vinaitsolution.pci.transmission.infrastructure.proprietes;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;

/**
 * Canal du système d'admission (ST-28, ADR 0038) : adresse et jeton fournis par l'exploitation (jamais dans le dépôt), délai de
 * réponse, version et type du message HL7 v2 provisoire (en attendant Q-81). Adresse vide : canal non configuré. Hors du poste local,
 * seule une adresse HTTPS est admise.
 */
@ConfigurationProperties("pci.transmission.admission")
public record ProprietesAdmission(String adresse, String jeton, Duration delai, String version, String typeMessage) {

    private static final Set<String> HOTES_LOCAUX = Set.of("localhost", "127.0.0.1");

    public ProprietesAdmission {
        delai = delai == null ? Duration.ofSeconds(10) : delai;
        version = version == null || version.isBlank() ? "2.5" : version;
        typeMessage = typeMessage == null || typeMessage.isBlank() ? "ADT^A08" : typeMessage;
        destination(adresse).filter(uri -> !"https".equals(uri.getScheme()) && !HOTES_LOCAUX.contains(uri.getHost())).ifPresent(uri -> {
            throw new IllegalStateException("pci.transmission.admission.adresse doit être en HTTPS");
        });
    }

    public Optional<URI> destination() {
        return destination(adresse);
    }

    public Optional<String> jetonPorteur() {
        return Optional.ofNullable(jeton).filter(valeur -> !valeur.isBlank());
    }

    private static Optional<URI> destination(String adresse) {
        return Optional.ofNullable(adresse).filter(valeur -> !valeur.isBlank()).map(URI::create);
    }

    @Override
    public String toString() {
        return "ProprietesAdmission[adresse=" + adresse + ", jeton=***, delai=" + delai + ", version=" + version + ", typeMessage="
                + typeMessage + "]";
    }
}
