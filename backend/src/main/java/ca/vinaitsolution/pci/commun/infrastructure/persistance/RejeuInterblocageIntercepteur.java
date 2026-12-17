package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Chaque commande et chaque requête est rejouée si sa transaction est victime d'un interblocage (ADR 0068). L'intercepteur est le
 * plus extérieur ({@link Ordered#HIGHEST_PRECEDENCE}) : il enveloppe la transaction du journal de configuration et celle du
 * gestionnaire, de sorte que la victime soit rejouée entière, journal compris, et jamais une moitié de transaction déjà condamnée.
 * <p>L'authentification de chaque requête lit aussi la base avant tout gestionnaire (tenant inscrit et actif, clé d'extraction,
 * permissions résolues, modules inactifs) : le décodage et la conversion du jeton sont deux frontières de plus, en lecture seule.
 * Rejouer la requête HTTP entière n'est pas possible, son corps ne se relit pas.
 */
@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RejeuInterblocageIntercepteur {

    private final RejeuInterblocage rejeu;

    public RejeuInterblocageIntercepteur(RejeuInterblocage rejeu) {
        this.rejeu = rejeu;
    }

    @Around("execution(public * ca.vinaitsolution.pci..application.*.gestionnaire.*Gestionnaire.traiter(..))"
            + " || execution(public * ca.vinaitsolution.pci.commun.infrastructure.securite.DecodeurControle.decode(..))"
            + " || execution(public * ca.vinaitsolution.pci.commun.infrastructure.securite.ConvertisseurJeton.convert(..))")
    public Object rejouer(ProceedingJoinPoint gestionnaire) {
        return rejeu.rejouer(() -> poursuivre(gestionnaire));
    }

    /** Une exception vérifiée inattendue (aucun gestionnaire n'en déclare) devient une erreur non vérifiée, propagée telle quelle. */
    static Object poursuivre(ProceedingJoinPoint gestionnaire) {
        try {
            return gestionnaire.proceed();
        } catch (RuntimeException | Error refus) {
            throw refus;
        } catch (Throwable inattendue) {
            throw new IllegalStateException(inattendue);
        }
    }
}
