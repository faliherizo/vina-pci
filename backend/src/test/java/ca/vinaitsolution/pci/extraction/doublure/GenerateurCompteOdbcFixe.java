package ca.vinaitsolution.pci.extraction.doublure;

import ca.vinaitsolution.pci.extraction.application.port.GenerateurCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;

import java.util.concurrent.atomic.AtomicInteger;

/** Noms et mots de passe ODBC prévisibles (ST-74) : « odbc_000…01 », « mot-de-passe-1 », puis la suite. */
public class GenerateurCompteOdbcFixe implements GenerateurCompteOdbc {

    private final AtomicInteger noms = new AtomicInteger();
    private final AtomicInteger motsDePasse = new AtomicInteger();

    @Override
    public NomCompteOdbc nom() {
        return new NomCompteOdbc("odbc_%016x".formatted(noms.incrementAndGet()));
    }

    @Override
    public MotDePasseOdbc motDePasse() {
        return new MotDePasseOdbc("mot-de-passe-" + motsDePasse.incrementAndGet());
    }
}
