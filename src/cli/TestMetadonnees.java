package cli;

import java.nio.file.Path;
import modele.Image;
import exploration.FabriqueImage;

public class TestMetadonnees {
	public static void main(String[] args) {
		if (args.length < 1) {
			System.out.println("Usage : TestMetadonnees <fichier>");
			return;
		}
		try {
			Image image = FabriqueImage.creer(Path.of(args[0]));
			System.out.println(image);
			System.out.println(image.getMetadonnees());
			System.out.println("Dissimulable : " + image.estDissimulable());
		} catch (Exception e) {
			System.out.println("Erreur : " + e.getMessage());
			e.printStackTrace();
		}
	}
}
