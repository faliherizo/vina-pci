package ca.vinaitsolution.pci.audit.infrastructure.interception.adaptateur;

import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.SortedMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/** Exécution de la commande interceptée (ADR 0013) : une exception non vérifiée passe telle quelle, une vérifiée est enveloppée. */
class InterceptionConfigurationAdaptateurTest {

    private static ProceedingJoinPoint levant(Throwable exception) {
        return (ProceedingJoinPoint) Proxy.newProxyInstance(ProceedingJoinPoint.class.getClassLoader(),
                new Class<?>[] {ProceedingJoinPoint.class}, (proxy, methode, arguments) -> {
                    throw exception;
                });
    }

    @Test
    void doitEnvelopperUneExceptionVerifieeInattendue() {
        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> InterceptionConfigurationAdaptateur.poursuivre(levant(new IOException("disque"))))
                .withCauseInstanceOf(IOException.class);
    }

    @Test
    void doitLaisserPasserUneErreurDuGestionnaire() {
        // Act & Assert
        assertThatExceptionOfType(StackOverflowError.class).isThrownBy(() -> InterceptionConfigurationAdaptateur.poursuivre(
                levant(new StackOverflowError())));
    }

    @Test
    void doitAplatirLaCommandeEnTriantLesValeursSimplesEtEnGardantLOrdreDesObjets() {
        // Arrange
        JsonNode commande = JsonMapper.builder().build().readTree("""
                {"locataire": {"valeur": "t-1"}, "auteur": {"sujet": "admin"}, "nom": "Sepsis", "retire": null,
                 "programmes": ["c", "a", "b"],
                 "regles": [{"code": "z", "seuil": 2}, {"code": "y", "seuil": 1}]}
                """);

        // Act
        SortedMap<String, String> contenu = InterceptionConfigurationAdaptateur.contenu(commande);

        // Assert
        assertThat(contenu).containsExactly(
                Map.entry("nom", "Sepsis"),
                Map.entry("programmes[0]", "a"), Map.entry("programmes[1]", "b"), Map.entry("programmes[2]", "c"),
                Map.entry("regles[0].code", "z"), Map.entry("regles[0].seuil", "2"),
                Map.entry("regles[1].code", "y"), Map.entry("regles[1].seuil", "1"));
    }
}
