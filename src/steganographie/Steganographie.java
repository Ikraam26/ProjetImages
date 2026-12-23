package steganographie;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;

import exception.SteganographieException;
import modele.Image;


/**
 * Cache un texte ASCII dans une image PNG avec canal alpha.
 * <p>
 * Un caractere occupe un pixel : ses 8 bits sont repartis par paquets de 2
 * dans les bits de poids faible des composantes A, R, G et B.
 * <p>
 * Format cache, a partir du premier pixel (ligne par ligne) :
 * tag "DEBUT" (5 octets), le texte, puis le tag "FIN" (3 octets).
 */
public class Steganographie {
	
	private static final String TAG_DEBUT = "DEBUT";
	private static final String TAG_FIN = "FIN";
	
	private Steganographie() { }
	
	/**
	 * Cache un texte dans l'image. Le fichier est modifie.
	 *
	 * @param image image PNG avec canal alpha
	 * @param texte texte ASCII a cacher
	 * @throws SteganographieException si l'image ou le texte ne convient pas
	 * @throws IOException si la lecture ou l'ecriture echoue
	 */
	
	public static void dissimuler(Image image , String texte) throws SteganographieException, IOException{
		verifierImage(image); //refuser tout ce qui est pas un PNG RGBA 
		if (texte == null || texte.isEmpty()) {
			throw new SteganographieException("Le texte a cacher est vide.");
		}
		if (!StandardCharsets.US_ASCII.newEncoder().canEncode(texte)) {
			throw new SteganographieException("Le texte doit etre en ASCII (sans accents).");
		}
		if (texte.contains(TAG_FIN)) {
			throw new SteganographieException("Le texte ne doit pas contenir " + TAG_FIN + ".");
		}
		byte[] message = (TAG_DEBUT + texte + TAG_FIN).getBytes(StandardCharsets.US_ASCII);
		Path chemin = image.getCheminFichier();
		IIOImage source = lire(chemin);
		// on récupère les pixels ; (BufferedImage) est une conversion de type
		BufferedImage originale = (BufferedImage) source.getRenderedImage();
		int largeur = originale.getWidth();
		int hauteur = originale.getHeight();
		
		long capacite = (long) largeur * hauteur; // un caractere par pixel
		if (message.length > capacite) {
			throw new SteganographieException("Texte trop long : " + texte.length()
					+ " caracteres, maximum "
					+ Math.max(capacite - TAG_DEBUT.length() - TAG_FIN.length(), 0) + ".");
		}
		// copie en ARGB 8 bits : les valeurs ecrites sont conservees exactement

		// image vide de même taille, avec alpha, rouge, vert, bleu
		BufferedImage copie = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_ARGB);
		// on écrit dans la copie, à partir du coin (0, 0)
		int[] pixels = originale.getRGB(0, 0, largeur, hauteur, null, 0, largeur);
		copie.setRGB(0, 0, largeur, hauteur, pixels, 0, largeur);
		// un tour de boucle par octet : l'octet i va dans le pixel i
				for (int i = 0; i < message.length; i++) {
					ecrireOctet(copie, i, message[i]);
				}
				// les pixels modifiés remplacent les anciens
				source.setRenderedImage(copie);
				// enregistrement sur le disque
				ecrire(source, chemin);
	}
	public static String extraire(Image image) throws SteganographieException, IOException {
	    verifierImage(image);

	    Path chemin = image.getCheminFichier();
	    IIOImage source = lire(chemin);
	    BufferedImage originale = (BufferedImage) source.getRenderedImage();

	    long capacite = (long) originale.getWidth() * originale.getHeight();

	    if (capacite < TAG_DEBUT.length()) {
	        throw new SteganographieException("Image trop petite");
	    }

	    for (int i = 0; i < TAG_DEBUT.length(); i++) {
	        char caractere = (char) lireOctet(originale, i);
	        if (caractere != TAG_DEBUT.charAt(i)) {
	            throw new SteganographieException("Aucun message cache");
	        }
	    }

	    StringBuilder message = new StringBuilder();
	    int tailleFin = TAG_FIN.length();

	    for (int i = TAG_DEBUT.length(); i < capacite; i++) {
	        message.append((char) lireOctet(originale, i));
	        int n = message.length();

	        if (n >= tailleFin && message.indexOf(TAG_FIN, n - tailleFin) == n - tailleFin) {
	            message.setLength(n - tailleFin);
	            return message.toString();
	        }
	    }

	    throw new SteganographieException("Tag de fin introuvable");
	}
	
	private static void verifierImage(Image image) throws SteganographieException {
		if (!image.estDissimulable()) {
			throw new SteganographieException(
					"Il faut une image PNG avec canal alpha (RGBA) : " + image.getNom());
		}
	}
	
	/** Ecrit un octet dans le pixel numero index. */
	private static void ecrireOctet(BufferedImage image, int index, int octet) {
		int x = index % image.getWidth();
		int y = index / image.getWidth();
		int argb = image.getRGB(x, y) & 0xFCFCFCFC; // efface les 2 bits faibles de A, R, G, B
		argb |= ((octet >> 6) & 3) << 24;
		argb |= ((octet >> 4) & 3) << 16;
		argb |= ((octet >> 2) & 3) << 8;
		argb |= octet & 3;
		image.setRGB(x, y, argb);
	}
	private static int lireOctet(BufferedImage image, int index) {
	    int x = index % image.getWidth();
	    int y = index / image.getWidth();

	    int argb = image.getRGB(x, y);
	    int a = (argb >> 24) & 3;
	    int r = (argb >> 16) & 3;
	    int g = (argb >> 8) & 3;
	    int b = argb & 3;

	    return (a << 6) | (r << 4) | (g << 2) | b;/** le << decale les bits vers la gauche a<<6 place alpha aux position 7 et 6*/ 
	}
	
	/** Lit les pixels et les metadonnees du fichier. */
	private static IIOImage lire(Path chemin) throws IOException {
		try (ImageInputStream flux = ImageIO.createImageInputStream(chemin.toFile())) {
			Iterator<ImageReader> lecteurs = ImageIO.getImageReaders(flux);
			if (!lecteurs.hasNext()) {
				throw new IOException("Image illisible : " + chemin);
			}
			ImageReader lecteur = lecteurs.next();
			try {
				lecteur.setInput(flux);
				return lecteur.readAll(0, null);
			} finally {
				lecteur.dispose();
			}
		}
	}
	/** Ecrit d'abord un fichier temporaire pour ne pas abimer l'original en cas d'erreur. */
	private static void ecrire(IIOImage image, Path chemin) throws IOException {
		Path temporaire = Files.createTempFile(chemin.toAbsolutePath().getParent(), "stg", ".png");
		ImageWriter ecrivain = ImageIO.getImageWritersByFormatName("png").next();
		try {
			try (ImageOutputStream flux = ImageIO.createImageOutputStream(temporaire.toFile())) {
				ecrivain.setOutput(flux);
				ecrivain.write(image);
			}
			Files.move(temporaire, chemin, StandardCopyOption.REPLACE_EXISTING);
		} finally {
			ecrivain.dispose();
			Files.deleteIfExists(temporaire);
		}
	}
		
	/**
	 * @param largeur largeur de l'image en pixels
	 * @param hauteur hauteur de l'image en pixels
	 * @return nombre maximal de caracteres cachables (un pixel par caractere,
	 *         moins les pixels pris par les tags de debut et de fin)
	 */
	public static long capaciteMax(int largeur, int hauteur) {
		return Math.max((long) largeur * hauteur - TAG_DEBUT.length() - TAG_FIN.length(), 0);
	}

}

