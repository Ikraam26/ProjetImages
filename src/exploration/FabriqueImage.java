package exploration;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import exception.FormatImageException;
import modele.Image;
import modele.ImageJPEG;
import modele.ImagePNG;

/**
 * Cree l'image du bon type (PNG ou JPEG) a partir d'un fichier.
 */
public class FabriqueImage {
	private static final int[] SIGNATURE_PNG = {0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

	/**
	 * Detecte le vrai type du fichier grace a ses premiers octets (magic numbers).
	 * @param  chemin chemin du fichier
	 * @return "image/png", "image/jpeg" ou null si ni l'un ni l'autre
	 */
	public static String detecterTypeMime(Path chemin) {
		try (InputStream flux = Files.newInputStream(chemin)) {
			byte[] debut = flux.readNBytes(8);
			if (commencePar(debut, SIGNATURE_PNG)) {
				return "image/png";
			}
			if (debut.length >= 3 && (debut[0] & 0xFF) == 0xFF
					&& (debut[1] & 0xFF) == 0xD8 && (debut[2] & 0xFF) == 0xFF) {
				return "image/jpeg";
			}
		} catch (IOException e) {
			// fichier illisible : considere comme non retenu
		}
		return null;
	}
	private static boolean commencePar(byte[] octets, int[] signature) {
		if (octets.length < signature.length) {
			return false;
		}
		for (int i = 0; i < signature.length; i++) {
			if ((octets[i] & 0xFF) != signature[i]) {
				return false;
			}
		}
		return true;
	}
	

	/**
	 * @param chemin chemin du fichier image
	 * @return l'objet ImagePNG ou ImageJPEG correspondant
	 * @throws FormatImageException si le fichier est absent, illisible ou n'est ni PNG ni JPEG
	 */
	public static Image creer(Path chemin) throws FormatImageException {
		if (!Files.isRegularFile(chemin)) {
			throw new FormatImageException("Fichier introuvable : " + chemin);
		}
		String typeMime = detecterTypeMime(chemin);
		try {
			if ("image/png".equals(typeMime)) { return new ImagePNG(chemin); }
			if ("image/jpeg".equals(typeMime)) { return new ImageJPEG(chemin); }
		} catch (IOException e) {
			throw new FormatImageException("Lecture impossible : " + e.getMessage());
		}
		throw new FormatImageException("Format d'image non reconnu : " + chemin);
	}
}