package ca.vinaitsolution.pci.configuration.domaine.valeur;

import java.util.Objects;

/**
 * Bloc d'un complément d'aide (MT-11, règle 4, H-3) : paragraphe de texte ou lien ; jamais de HTML. Un lien vise une adresse
 * {@code https://} ou un chemin interne de l'application.
 */
public sealed interface BlocAide permits BlocAide.Paragraphe, BlocAide.Lien {

    int TEXTE_MAXIMAL = 2000;
    int LIBELLE_MAXIMAL = 120;

    /** Paragraphe de texte brut. */
    record Paragraphe(String texte) implements BlocAide {

        public Paragraphe {
            Objects.requireNonNull(texte, "texte");
        }

        public boolean estValide() {
            return !texte.isBlank() && texte.length() <= TEXTE_MAXIMAL;
        }
    }

    /** Lien : libellé affiché et adresse sûre. */
    record Lien(String libelle, String adresse) implements BlocAide {

        public Lien {
            Objects.requireNonNull(libelle, "libelle");
            Objects.requireNonNull(adresse, "adresse");
        }

        public boolean aUnLibelleValide() {
            return !libelle.isBlank() && libelle.length() <= LIBELLE_MAXIMAL;
        }

        /** Seuls {@code https://hôte…} et un chemin interne {@code /…} (pas {@code //}, qui changerait d'hôte) sont admis. */
        public boolean aUneAdresseSure() {
            return adresse.matches("https://[^\\s/]+(/\\S*)?") || adresse.matches("/(?!/)\\S*");
        }
    }
}
