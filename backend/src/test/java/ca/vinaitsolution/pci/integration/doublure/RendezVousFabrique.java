package ca.vinaitsolution.pci.integration.doublure;

/**
 * Messages {@code SIU} fictifs (ST-51, HL7 2.5) : patient de {@link Hl7Fabrique} (dossier H-123), rendez-vous RDV-77 chez eRDV le
 * 2026-11-10 à 09:00, en clinique CLIN-ORTHO de l'établissement HULL. Aucune donnée réelle.
 */
public final class RendezVousFabrique {

    public static final String DEBUT = "202611100900";
    public static final String PID = "PID|1||H-123^^^HULL^MR||Tremblay^Jeanne||19850412|F";

    private RendezVousFabrique() {
    }

    /** SCH : placer (SCH-1), filler (SCH-2), début en SCH-11.4 (vide : absent). */
    public static String sch(String placer, String filler, String debut) {
        return "SCH|" + placer + "|" + filler + "|||||Suivi^Suivi||||^^^" + debut;
    }

    /** AIL-3 : clinique (composante 1) et établissement (composante 4). */
    public static String ail(String clinique, String etablissement) {
        return "AIL|1||" + clinique + "^^^" + etablissement;
    }

    public static String entete(String evenement, String controle) {
        return "MSH|^~\\&|ERDV|HULL|PCI|SQO|20261102083000||SIU^" + evenement + "|" + controle + "|P|2.5";
    }

    /** Message complet : MSH, SCH, PID, puis les segments donnés (AIS, AIL…). */
    public static String message(String evenement, String controle, String sch, String... suite) {
        return String.join("\r", entete(evenement, controle), sch, PID, String.join("\r", suite));
    }

    /** Rendez-vous RDV-77 type, à la clinique CLIN-ORTHO de HULL. */
    public static String type(String evenement, String controle) {
        return message(evenement, controle, sch("PLA-1^ERDV", "RDV-77^ERDV", DEBUT), ail("CLIN-ORTHO", "HULL"));
    }
}
