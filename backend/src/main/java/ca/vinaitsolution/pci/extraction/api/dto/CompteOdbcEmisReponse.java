package ca.vinaitsolution.pci.extraction.api.dto;

/** Compte ODBC créé ou renouvelé : nom de connexion et mot de passe, montré cette seule fois (ST-74). */
public record CompteOdbcEmisReponse(String nom, String motDePasse) {

    @Override
    public String toString() {
        return "CompteOdbcEmisReponse[nom=" + nom + ", motDePasse=***]";
    }
}
