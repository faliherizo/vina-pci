package ca.vinaitsolution.pci;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** Point d'entrée de la plateforme PCI (monolithe modulaire, ADR 0001). */
@SpringBootApplication
@ConfigurationPropertiesScan
public class PciApplication {

    public static void main(String[] arguments) {
        SpringApplication.run(PciApplication.class, arguments);
    }
}
