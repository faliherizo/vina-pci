package ca.vinaitsolution.pci.extraction.application.vue;

/**
 * Compte ODBC tout juste créé ou renouvelé : le mot de passe n'est remis qu'à cette réponse, puis plus jamais. {@code valeur} est le
 * nom du compte, identifiant de l'objet au journal de configuration (MT-05).
 */
public record CompteOdbcEmisVue(String valeur, String motDePasse) {

    @Override
    public String toString() {
        return "CompteOdbcEmisVue[valeur=" + valeur + ", motDePasse=***]";
    }
}
