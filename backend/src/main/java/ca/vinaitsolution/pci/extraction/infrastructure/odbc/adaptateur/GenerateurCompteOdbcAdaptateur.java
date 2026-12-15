package ca.vinaitsolution.pci.extraction.infrastructure.odbc.adaptateur;

import ca.vinaitsolution.pci.extraction.application.port.GenerateurCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;

/**
 * Nom de 64 bits et mot de passe de 256 bits d'aléa cryptographique (ST-74). Le mot de passe est en Base64 URL sans remplissage :
 * ASCII seulement, sans caractère qu'une chaîne de connexion ODBC devrait échapper. Il est tiré à nouveau s'il ne compte pas trois
 * des quatre familles de caractères (majuscules, minuscules, chiffres, symboles) : la politique de complexité que SQL Server impose
 * à un utilisateur contenu, sans dérogation possible, refuserait sinon la création du compte (environ une fois sur 7 000).
 */
public class GenerateurCompteOdbcAdaptateur implements GenerateurCompteOdbc {

    static final int OCTETS_NOM = 8;
    static final int OCTETS_MOT_DE_PASSE = 32;
    static final int FAMILLES_EXIGEES = 3;
    private static final List<Pattern> FAMILLES = List.of(Pattern.compile("[A-Z]"), Pattern.compile("[a-z]"), Pattern.compile("[0-9]"),
            Pattern.compile("[_-]"));

    private final Random aleatoire;

    public GenerateurCompteOdbcAdaptateur() {
        this(new SecureRandom());
    }

    /** @param aleatoire source d'aléa ({@link SecureRandom} en production) */
    public GenerateurCompteOdbcAdaptateur(Random aleatoire) {
        this.aleatoire = aleatoire;
    }

    @Override
    public NomCompteOdbc nom() {
        return new NomCompteOdbc("odbc_" + HexFormat.of().formatHex(octets(OCTETS_NOM)));
    }

    @Override
    public MotDePasseOdbc motDePasse() {
        String motDePasse;
        do {
            motDePasse = Base64.getUrlEncoder().withoutPadding().encodeToString(octets(OCTETS_MOT_DE_PASSE));
        } while (familles(motDePasse) < FAMILLES_EXIGEES);
        return new MotDePasseOdbc(motDePasse);
    }

    private static long familles(String motDePasse) {
        return FAMILLES.stream().filter(famille -> famille.matcher(motDePasse).find()).count();
    }

    private byte[] octets(int nombre) {
        byte[] octets = new byte[nombre];
        aleatoire.nextBytes(octets);
        return octets;
    }
}
