package ca.vinaitsolution.pci.transmission.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.transmission.application.commande.DefinirDesignationCommande;
import ca.vinaitsolution.pci.transmission.domaine.entite.Designation;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Désigne l'état déclencheur et les programmes déclarables (ST-07 a, règles 1 et 4) : identifiants bien formés, au plus 100 programmes. */
public class DefinirDesignationGestionnaire {

    public static final int PROGRAMMES_MAXIMUM = 100;
    static final String VALEUR_INVALIDE = "transmission.valeur-invalide";
    static final String TROP_DE_PROGRAMMES = "transmission.programmes-trop-nombreux";
    private static final Pattern IDENTIFIANT = Pattern.compile("[0-9a-fA-F]{8}-([0-9a-fA-F]{4}-){3}[0-9a-fA-F]{12}");

    private final DesignationRepository designations;

    public DefinirDesignationGestionnaire(DesignationRepository designations) {
        this.designations = designations;
    }

    @ModificationConfiguration(domaine = "transmission.designation.definir")
    public void traiter(DefinirDesignationCommande commande) {
        Optional<String> etat = Optional.ofNullable(commande.etatDeclencheur()).map(String::strip).filter(texte -> !texte.isEmpty());
        List<ErreurChamp> erreurs = new ArrayList<>();
        if (etat.filter(texte -> !IDENTIFIANT.matcher(texte).matches()).isPresent()) {
            erreurs.add(new ErreurChamp("etatDeclencheur", VALEUR_INVALIDE));
        }
        if (commande.programmes().stream().anyMatch(programme -> programme == null || !IDENTIFIANT.matcher(programme).matches())) {
            erreurs.add(new ErreurChamp("programmes", VALEUR_INVALIDE));
        } else if (commande.programmes().size() > PROGRAMMES_MAXIMUM) {
            erreurs.add(new ErreurChamp("programmes", TROP_DE_PROGRAMMES));
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        designations.enregistrer(new Designation(commande.locataire(), etat.map(UUID::fromString),
                commande.programmes().stream().map(UUID::fromString).collect(Collectors.toSet()), commande.portagesVersAdmission(),
                commande.declarationsManuelles()));
    }
}
