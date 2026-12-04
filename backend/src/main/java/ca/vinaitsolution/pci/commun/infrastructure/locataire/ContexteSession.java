package ca.vinaitsolution.pci.commun.infrastructure.locataire;

/**
 * Variables de session que les politiques d'isolation de la base lisent (ADR 0004, ADR 0039). Chaque SGBD a son mécanisme :
 * paramètre de session transactionnel pour PostgreSQL, contexte de session pour SQL Server, contexte applicatif pour Oracle ; une
 * implémentation par moteur, choisie par {@code pci.sgbd.moteur}. Portée : la transaction courante, jamais au-delà.
 */
public interface ContexteSession {

    void declarer(VariableSession variable, String valeur);
}
