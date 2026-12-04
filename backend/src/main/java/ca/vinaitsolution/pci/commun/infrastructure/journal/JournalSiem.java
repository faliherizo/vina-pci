package ca.vinaitsolution.pci.commun.infrastructure.journal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.slf4j.spi.LoggingEventBuilder;
import org.springframework.stereotype.Component;

/**
 * Flux des faits de sécurité vers le SIEM (ST-40, ADR 0042) : une entrée de ce journal, étiquetée {@code SIEM}, en champs ECS. Elle
 * rejoint le journal applicatif JSON (sortie standard) que le collecteur de l'hébergement achemine au SIEM : le collecteur la
 * reconnaît à son étiquette, sans analyse du message.
 */
@Component
public class JournalSiem {

    public static final Marker ETIQUETTE = MarkerFactory.getMarker("SIEM");
    private static final Logger JOURNAL = LoggerFactory.getLogger(JournalSiem.class);

    public void consigner(FaitSiem fait) {
        LoggingEventBuilder entree = JOURNAL.atInfo().addMarker(ETIQUETTE)
                .addKeyValue("event.kind", "event")
                .addKeyValue("event.category", fait.categorie().ecs())
                .addKeyValue("event.action", fait.action())
                .addKeyValue("event.outcome", fait.estReussi() ? "success" : "failure");
        fait.champs().forEach(entree::addKeyValue);
        entree.log("Fait de sécurité : {}", fait.action());
    }
}
