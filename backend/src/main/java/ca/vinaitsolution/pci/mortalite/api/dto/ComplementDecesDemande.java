package ca.vinaitsolution.pci.mortalite.api.dto;

/** Complément d'un décès (ST-34) : cause et imputabilité ; tout champ manquant est signalé par une erreur de champ (RFC 9457). */
public record ComplementDecesDemande(String cause, String imputabilite) {

    @Override
    public String toString() {
        return "ComplementDecesDemande[***]";
    }
}
