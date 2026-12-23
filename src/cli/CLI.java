package cli;


import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import modele.Image;
import exploration.ExplorateurDossier;
import exploration.FabriqueImage;
import exploration.FiltreImage;
import exception.FormatImageException;
import steganographie.HistoriqueSteganographie;
import steganographie.Steganographie;
import exception.SteganographieException;

/**
 * Interface en ligne de commande (-h, -d, -f, -s, -e).
 */
public class CLI {

	public static void main(String[] args) {
		if (args.length == 0) {
			System.out.println("Erreur : parametres manquants. Tapez -h ou --help pour l'aide.");
			return;
		}
		String option = args[0];

		if (option.equals("-h") || option.equals("--help")) {
			afficherAide();
		} else if (option.equals("-d") && args.length >= 2) {
			traiterDossier(args[1]);
		} else if (option.equals("-f") && args.length == 2) {
			traiterFichier(args[1]);
		} else if (args.length == 4 && option.equals("-f") && args[2].equals("-s")) {
			cacherTexte(args[1], args[3]);
		} else if (option.equals("-f") && args.length == 3 && args[2].equals("-e")) {
			extraireTexte(args[1]);
		} else {
			System.out.println("Parametres invalides. Tapez -h ou --help pour l'aide.");
		}
	}

	private static void afficherAide() {
		System.out.println("Utilisation :");
		System.out.println("  -h, --help        affiche cette aide");
		System.out.println("  -d <dossier>      liste les images PNG/JPEG d'un dossier");
		System.out.println("  -f <fichier>      affiche les metadonnees d'une image");
		System.out.println("  -f <fichier> -s \"texte\"   cache un texte");
		System.out.println("  -f <fichier> -e   extrait le texte cache ");
	}

	private static void traiterDossier(String chemin) {
		ExplorateurDossier explorateur = new ExplorateurDossier(new FiltreImage());
		ArrayList<Image> imagesList = explorateur.explorer(Path.of(chemin));
		System.out.println(imagesList.size() + " image(s) trouvee(s)");
		for (Image image : imagesList) {
			System.out.println(image.getNom() + " | " + image.getTailleFormatee()
					+ " | " + image.getTypeMime() + " | " + image.getCheminFichier());
		}
		for (String erreur : explorateur.getErreurs()) {
			System.out.println("Erreur : " + erreur);
		}
	}

	private static void traiterFichier(String chemin) {
		try {
			Image image = FabriqueImage.creer(Path.of(chemin));
			System.out.println(image);
			System.out.println(image.getMetadonnees());
			System.out.println("Dissimulable : " + image.estDissimulable());
		} catch (FormatImageException|IOException e) {
			System.out.println("Erreur : " + e.getMessage());
		}
	}

	private static void cacherTexte(String chemin, String texte) {
		try {
			Image image = FabriqueImage.creer(Path.of(chemin));
			Steganographie.dissimuler(image, texte);
			System.out.println("Texte cache dans " + chemin);
			enregistrerDansHistorique(image);
		} catch (FormatImageException | SteganographieException | IOException e) {
			System.out.println("Erreur : " + e.getMessage());
		}
	}

	/** Memorise l'image modifiee : la liste est partagee avec l'interface graphique. */
	private static void enregistrerDansHistorique(Image image) {
		try {
			HistoriqueSteganographie.enregistrer(image.getCheminFichier());
		} catch (IOException e) {
			System.out.println("Le texte est cache, mais l'historique n'a pas pu etre sauvegarde : "
					+ e.getMessage());
		}
	}

	private static void extraireTexte(String chemin) {
		try {
			Image image = FabriqueImage.creer(Path.of(chemin));
			String texte = Steganographie.extraire(image);
			System.out.println("Texte cache : " + texte);
		} catch (FormatImageException | SteganographieException | IOException e) {
			System.out.println("Erreur : " + e.getMessage());
		}
	}

}
