package ca.vinaitsolution.pci.integration.doublure;

import java.util.Arrays;
import java.util.stream.Stream;

/** Messages {@code BAR^P12} fictifs (ST-46) : patient de {@link Hl7Fabrique}, un acte par segment PR1. */
public final class ActesFabrique {

    public static final String MOMENT = "202611020830";

    private ActesFabrique() {
    }

    /** PR1-3 code (composante 1), PR1-5 moment, PR1-11 chirurgien (composante 1). */
    public static String pr1(String code, String moment, String chirurgien) {
        return "PR1|1|CCI|" + code + "^Intervention^CCI||" + moment + "||||||" + chirurgien;
    }

    public static String message(String evenement, String controle, String... pr1) {
        Hl7Fabrique adt = Hl7Fabrique.adt(evenement, controle);
        String entete = adt.entete().replace("ADT^", "BAR^");
        String[] debut = {entete, "EVN|" + evenement + "|" + MOMENT, "PID|1||H-123^^^HULL^MR||Tremblay^Jeanne||19850412|F",
            adt.pv1(MOMENT, "")};
        return String.join("\r", Stream.concat(Arrays.stream(debut), Arrays.stream(pr1)).toList());
    }

    /** Sans segment PV1 : établissement inconnu. */
    public static String sansVisite(String controle, String pr1) {
        return String.join("\r", Hl7Fabrique.adt("P12", controle).entete().replace("ADT^", "BAR^"), "EVN|P12|" + MOMENT,
                "PID|1||H-123^^^HULL^MR||Tremblay^Jeanne||19850412|F", pr1);
    }
}
