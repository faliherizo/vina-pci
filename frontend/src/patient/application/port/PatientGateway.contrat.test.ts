import { contratPatientGateway, FICHE_TREMBLAY } from "../../../test/contratPatientGateway";
import { PatientMemoire } from "../../../test/PatientMemoire";

contratPatientGateway("doublure en mémoire", () =>
  new PatientMemoire([FICHE_TREMBLAY], { "i-1": "046454286" }, [{ id: "t-nas", libelles: { "fr-CA": "NAS" } }]));
