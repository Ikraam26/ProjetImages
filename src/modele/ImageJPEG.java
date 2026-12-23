package modele;

import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.Metadata;
import com.drew.metadata.MetadataException;
import com.drew.metadata.jpeg.JpegDirectory;
import java.io.IOException;
import java.nio.file.Path;

import exception.* ; 
/**
 * Represente un fichier image au format JPEG.
 */

public class ImageJPEG extends Image  {
	/**
	 * contructeur de la classe
	 * @param cheminFichier chemin du fichier
	 * @throws IOException si les infos du file sont illisible
	 */
	public ImageJPEG(Path cheminFichier) throws IOException {
	    super(cheminFichier, "image/jpeg");
	}
	
	@Override
	public Metadonnees extraireMetadonnees() throws IOException, FormatImageException {
		try {
			Metadata source = ImageMetadataReader.readMetadata(getCheminFichier().toFile());
			JpegDirectory jpeg = source.getFirstDirectoryOfType(JpegDirectory.class);
			if (jpeg == null) {
				throw new FormatImageException("JPEG illisible : " + getNom());
			}
			// un JPEG n'a pas de canal alpha
			Metadonnees meta = new Metadonnees(jpeg.getImageWidth(), jpeg.getImageHeight(), false);
			LecteurExif.completer(source, meta);
			return meta;
		} catch (ImageProcessingException | MetadataException e) {
			throw new FormatImageException("JPEG illisible : " + getNom() + " (" + e.getMessage() + ")");
		}
	}
	
}
