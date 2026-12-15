package ca.vinaitsolution.pci.conventions;

import ca.vinaitsolution.pci.commun.infrastructure.proprietes.ProprietesSgbd;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Inventaire du code de production qui lie la plateforme à un moteur (ADR 0039) : constructions SQL propres à PostgreSQL, emploi de
 * {@code JdbcClient} (SQL écrit à la main) plutôt que Spring Data, et requêtes natives JPA, dont le texte échappe au dialecte. Les paquets des dialectes
 * ({@code commun.infrastructure.sgbd.<moteur>} : PostgreSQL, SQL Server depuis ST-70) en sont exclus : c'est là que le SQL propre à
 * un moteur doit vivre.
 */
final class InventaireSqlNatif {

    static final Path RACINE = Path.of("src/main/java/ca/vinaitsolution/pci");
    /** Liste fermée : un paquet de dialecte par moteur connu, jamais un autre sous-paquet de {@code sgbd}. */
    private static final Pattern DIALECTE = Pattern.compile("commun/infrastructure/sgbd/("
            + Arrays.stream(ProprietesSgbd.Moteur.values()).map(moteur -> moteur.name().toLowerCase(Locale.ROOT))
                    .collect(Collectors.joining("|"))
            + ")/.+");

    /** Requêtes natives JPA ou Spring Data : leur SQL n'est pas traduit par le dialecte, quel que soit son contenu. */
    private static final Pattern REQUETE_NATIVE = Pattern.compile("createNativeQuery|nativeQuery\\s*=\\s*true|@NativeQuery\\b");

    /** Constructions refusées par SQL Server ou Oracle (ou dont la syntaxe y diffère). */
    static final Map<String, Pattern> CONSTRUCTIONS_POSTGRESQL = constructions();

    private InventaireSqlNatif() {
    }

    private static Map<String, Pattern> constructions() {
        Map<String, Pattern> constructions = new LinkedHashMap<>();
        constructions.put("set_config", Pattern.compile("set_config"));
        constructions.put("current_setting", Pattern.compile("current_setting"));
        constructions.put("transtypage ::", Pattern.compile(
                "::(uuid|text|int|integer|bigint|smallint|date|timestamp|timestamptz|jsonb|json|numeric|boolean|varchar|interval)\\b"));
        constructions.put("ON CONFLICT", Pattern.compile("ON CONFLICT"));
        constructions.put("jsonb", Pattern.compile("\\bjsonb\\b"));
        constructions.put("generate_series", Pattern.compile("generate_series"));
        constructions.put("FILTER (WHERE", Pattern.compile("FILTER \\(WHERE"));
        constructions.put("make_interval", Pattern.compile("make_interval"));
        constructions.put("INTERVAL littéral", Pattern.compile("INTERVAL '"));
        constructions.put("RETURNING", Pattern.compile("\\bRETURNING\\b"));
        constructions.put("array_agg", Pattern.compile("array_agg"));
        constructions.put("string_agg", Pattern.compile("string_agg"));
        constructions.put("gen_random_uuid", Pattern.compile("gen_random_uuid"));
        constructions.put("ILIKE", Pattern.compile("\\bILIKE\\b"));
        constructions.put("DISTINCT ON", Pattern.compile("DISTINCT ON"));
        constructions.put("date_trunc", Pattern.compile("date_trunc"));
        constructions.put("EXTRACT(EPOCH", Pattern.compile("EXTRACT\\(EPOCH"));
        constructions.put("LIMIT", Pattern.compile("\\bLIMIT\\s+[:?0-9]"));
        constructions.put("OFFSET", Pattern.compile("\\bOFFSET\\s+[:?0-9]"));
        return Map.copyOf(constructions);
    }

    /** Fichier (relatif à la racine du paquet) → constructions PostgreSQL qu'il contient, séparées par des virgules. */
    static SortedMap<String, String> resumeSqlPostgresql() {
        SortedMap<String, String> inventaire = new TreeMap<>();
        sources().forEach((fichier, texte) -> {
            Set<String> trouvees = constructionsDe(texte);
            if (!trouvees.isEmpty()) {
                inventaire.put(fichier, String.join(", ", trouvees));
            }
        });
        return inventaire;
    }

    /** Constructions PostgreSQL présentes dans un texte, dans l'ordre alphabétique. */
    static Set<String> constructionsDe(String texte) {
        Set<String> trouvees = new TreeSet<>();
        CONSTRUCTIONS_POSTGRESQL.forEach((nom, motif) -> {
            if (motif.matcher(texte).find()) {
                trouvees.add(nom);
            }
        });
        return trouvees;
    }

    /** Fichiers qui passent du SQL natif à JPA ou à Spring Data. */
    static Set<String> requetesNatives() {
        Set<String> fichiers = new TreeSet<>();
        sources().forEach((fichier, texte) -> {
            if (estNatif(texte)) {
                fichiers.add(fichier);
            }
        });
        return fichiers;
    }

    static boolean estNatif(String texte) {
        return REQUETE_NATIVE.matcher(texte).find();
    }

    /** Fichiers qui écrivent leur SQL avec {@code JdbcClient}. */
    static Set<String> jdbcClient() {
        Set<String> fichiers = new TreeSet<>();
        sources().forEach((fichier, texte) -> {
            if (texte.contains("JdbcClient")) {
                fichiers.add(fichier);
            }
        });
        return fichiers;
    }

    private static Map<String, String> sources() {
        Map<String, String> sources = new TreeMap<>();
        try (Stream<Path> chemins = Files.walk(RACINE)) {
            chemins.filter(chemin -> chemin.toString().endsWith(".java"))
                    .forEach(chemin -> {
                        String relatif = RACINE.relativize(chemin).toString().replace('\\', '/');
                        if (!DIALECTE.matcher(relatif).matches()) {
                            sources.put(relatif, lire(chemin));
                        }
                    });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return sources;
    }

    private static String lire(Path chemin) {
        try {
            return Files.readString(chemin);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
