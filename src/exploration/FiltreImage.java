package exploration;

import java.nio.file.Files;
import java.nio.file.Path;
/**
 * Filtre qui accepte seulement les fichiers images PNG et JPEG.
 */
public class FiltreImage implements Filtre {
/**
 * Extention autorisees pour les image
 */
	private static final String[] EXTENSIONS  = {"png", "jpg", "jpeg"};

	/**
	 * on vas verifier la validité de l extention
	 * @param chemin chemin du fichier
	 * @return true si l extention est valide
	 */
	public boolean extensionValide(Path chemin) {
		Path nomChemin = chemin.getFileName();/** * garde le dernier element du chemin nom.extention */
		String nom = nomChemin.toString().toLowerCase();/** * le converti en chaine de caractere */
		

		for (String extension : EXTENSIONS) {
			if (nom.endsWith("." + extension)) /** * si le nomFichier fini avec l une des extentions du tableau*/
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * Verifier si le fichier est une image PNG et JPEG
	 * (extension ET type reel lu dans les premiers octets du fichier)
	 * @param  chemin du fichier
	 * @return true si le fichier est une image valide, sinon false
	 */
	@Override
	public boolean accepter(Path chemin) {
		return Files.isRegularFile(chemin)
				&& extensionValide(chemin)
				&& FabriqueImage.detecterTypeMime(chemin) != null;
	}

}