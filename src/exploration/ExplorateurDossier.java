package exploration;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;

import exception.FormatImageException;
import modele.Image;

/**
 * Explore un dossier et tous ses sous-dossiers pour recuperer les images
 * acceptees par un filtre.
 */

public class ExplorateurDossier {

	private Filtre filtre;
	private ArrayList<String> erreurs;
	
	/** @param filtre filtre decidant quels fichiers sont retenus */

	public ExplorateurDossier(Filtre filtre) {
		this.filtre = filtre;
		this.erreurs = new ArrayList<String>();
	}
	
	/**
	 * @param racine dossier de depart
	 * @return la liste des images trouvees (les problemes sont dans getErreurs())
	 */

	public ArrayList<Image> explorer(Path racine) {
		erreurs.clear();
		ArrayList<Image> images = new ArrayList<>();

		explorerRecursif(racine, images);

		return images;
	}

	private void explorerRecursif(Path dossier, ArrayList<Image> images) {
		File[] fichiers = dossier.toFile().listFiles();

		if (fichiers == null) {
			erreurs.add("Impossible de lire le dossier : " + dossier);
			return;
		}
		Arrays.sort(fichiers); // ordre stable d'une execution a l'autre
		/** * parcourir les element du dossier*/
		for (File element : fichiers) {
			Path elementChemin = element.toPath();
			// NOFOLLOW_LINKS : evite de boucler a l'infini sur un lien symbolique cyclique

			/** * si l element est un dossier on l explore a son tour*/
			if (Files.isDirectory(elementChemin ,LinkOption.NOFOLLOW_LINKS)) {
				explorerRecursif(elementChemin, images);
			}
			/** *sinon on verifie si le filtre accepte le fichier*/
			else if (filtre.accepter(elementChemin)) {
				try {
					Image image = FabriqueImage.creer(elementChemin);
					images.add(image);
				} catch (FormatImageException e) {
					erreurs.add("Erreur avec les fichiers " + elementChemin + " : " + e.getMessage());
				}
			}
		}
	}

	/** @return les erreurs rencontrees pendant la derniere exploration */
	public ArrayList<String> getErreurs() {
		return erreurs;
	}
}