package ca.vinaitsolution.pci.support;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Capture les lignes d'un journal applicatif pendant un test (normes §3.4) : message, niveau, contexte (MDC), exception. */
public final class JournalCapture implements AutoCloseable {

    private final Logger journal;
    private final ListAppender<ILoggingEvent> lignes = new ListAppender<>();

    private JournalCapture(Class<?> source) {
        this.journal = (Logger) LoggerFactory.getLogger(source);
        lignes.start();
        journal.addAppender(lignes);
    }

    public static JournalCapture de(Class<?> source) {
        return new JournalCapture(source);
    }

    public List<ILoggingEvent> lignes() {
        return List.copyOf(lignes.list);
    }

    @Override
    public void close() {
        journal.detachAppender(lignes);
        lignes.stop();
    }

    /** Paires clé-valeur d'une ligne (champs ECS des faits SIEM, ST-40). */
    public static Map<String, Object> champs(ILoggingEvent ligne) {
        Map<String, Object> champs = new TreeMap<>();
        ligne.getKeyValuePairs().forEach(paire -> champs.put(paire.key, paire.value));
        return champs;
    }
}
