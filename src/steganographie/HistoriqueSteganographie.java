package steganographie;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Historique des images dans lesquelles un texte a ete cache.
 * <p>
 * La liste est sauvegardee dans un fichier texte place dans le dossier personnel de l'utilisateur. Elle est
 * donc retrouvee d'une execution a l'autre, en mode console comme en mode graphique.
 */
public final class HistoriqueSteganographie {

	/** Fichier de sauvegarde : ~/ProjetImages_historique.txt */
	private static final Path FICHIER = Path.of(
			System.getProperty("user.home"), "ProjetImages_historique.txt");

	private HistoriqueSteganographie() { }

	/**
	 * Lit l'historique sauvegarde. Les lignes vides et les images qui n'existent
	 * plus sur le disque sont ignorees.
	 *
	 * @return les chemins absolus des images, dans l'ordre d'ajout
	 * @throws IOException si le fichier existe mais ne peut pas etre lu
	 */
	public static List<String> charger() throws IOException {
		List<String> images = new ArrayList<>();
		if (!Files.exists(FICHIER)) {
			return images;
		}
		for (String ligne : Files.readAllLines(FICHIER, StandardCharsets.UTF_8)) {
			String chemin = ligne.trim();
			if (!chemin.isEmpty() && existe(chemin)) {
				images.add(chemin);
			}
		}
		return images;
	}

	/**
	 * Ajoute une image a l'historique (sans doublon) et sauvegarde le fichier.
	 *
	 * @param chemin chemin de l'image dans laquelle un texte vient d'etre cache
	 * @throws IOException si la sauvegarde echoue
	 */
	public static void enregistrer(Path chemin) throws IOException {
		Set<String> images = new LinkedHashSet<>(charger());
		if (images.add(normaliser(chemin))) {
			Files.write(FICHIER, images, StandardCharsets.UTF_8);
		}
	}

	/**
	 * @param chemin un chemin quelconque (relatif, avec "..", etc.)
	 * @return sa forme absolue et normalisee, utilisee comme cle dans l'historique
	 */
	public static String normaliser(Path chemin) {
		return chemin.toAbsolutePath().normalize().toString();
	}

	private static boolean existe(String chemin) {
		try {
			return Files.exists(Path.of(chemin));
		} catch (InvalidPathException e) {
			return false;
		}
	}
}