package cli;

import java.nio.file.Path;
import java.util.ArrayList;

import modele.Image;
import exploration.ExplorateurDossier;
import exploration.Filtre;
import exploration.FiltreImage;

public class TestExplorateur {

	public static void main(String[] args) {
		if (args.length < 1) {
			System.out.println("Usage : TestExplorateur <dossier>");
			return;
		}
		Filtre filtre = new FiltreImage();

		ExplorateurDossier explorateur = new ExplorateurDossier(filtre);

		Path racine = Path.of(args[0]);

		ArrayList<Image> imageList = explorateur.explorer(racine);

		System.out.println(imageList.size() + " image(s) trouvee(s)");

		for (Image image : imageList) {
			System.out.println(image.getNom()
					+ " | " + image.getTailleFormatee()
					+ " | " + image.getDateModif()
					+ " | " + image.getTypeMime()
					+ " | " + image.getCheminFichier());
		}
		ArrayList<String> erreurs = explorateur.getErreurs();

		if (erreurs.isEmpty()) {
			System.out.println("Aucune erreur");
		} else {
			for (String erreurTexte : erreurs) {
				System.out.println("Erreur : " + erreurTexte);
			}
		}
	}
}