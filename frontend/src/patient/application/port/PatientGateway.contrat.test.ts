import { contratPatientGateway, FICHE_TREMBLAY, FUSION_TREMBLAY } from "../../../test/contratPatientGateway";
import { PatientMemoire } from "../../../test/PatientMemoire";

contratPatientGateway("doublure en mémoire", () => {
  const memoire = new PatientMemoire([FICHE_TREMBLAY], { "i-1": "046454286" }, [{ id: "t-nas", libelles: { "fr-CA": "NAS" } }]);
  memoire.codesTypes = { "t-nas": "NAS" };
  memoire.recherchables = [{ code: "NAS", libelles: { "fr-CA": "NAS" } }];
  memoire.fusionsDossiers = [FUSION_TREMBLAY];
  return memoire;
});
