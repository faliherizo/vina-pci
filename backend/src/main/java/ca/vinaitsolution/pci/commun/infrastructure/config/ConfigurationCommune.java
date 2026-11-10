package ca.vinaitsolution.pci.commun.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.time.Clock;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

/** Horloge et langue négociée. Le fuseau est celui de la plateforme ; le fuseau propre à chaque tenant arrive avec MT-01. */
@Configuration
public class ConfigurationCommune {

    static final Locale FRANCAIS = Locale.forLanguageTag("fr-CA");
    static final Locale ANGLAIS = Locale.forLanguageTag("en-CA");

    @Bean
    Clock horloge(@Value("${pci.fuseau-horaire}") String fuseau) {
        return Clock.system(ZoneId.of(fuseau));
    }

    @Bean
    LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolveur = new AcceptHeaderLocaleResolver();
        resolveur.setSupportedLocales(List.of(FRANCAIS, ANGLAIS));
        resolveur.setDefaultLocale(FRANCAIS);
        return resolveur;
    }
}
