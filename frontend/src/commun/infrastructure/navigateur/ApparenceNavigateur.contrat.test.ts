import { contratApparence } from "../../../test/contratApparence";
import { MediaFactice } from "../../../test/MediaFactice";
import { ApparenceNavigateur } from "./ApparenceNavigateur";

contratApparence("stockage local du navigateur", () => {
  localStorage.clear();
  return new ApparenceNavigateur(localStorage, document.createElement("html"), new MediaFactice(false).requete());
});
