package modele;

import java.io.BufferedInputStream;

import java.io.DataInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import exception.* ; 
import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.Metadata;

/**
 * Represente un fichier image au format PNG.
 */
public class ImagePNG extends Image {
	
private static final int[] SIGNATURE = {0x89 , 0x50 ,0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
/** Type de couleur PNG "RGB + alpha" (4 composantes par pixel). */
private static final int TYPE_RGBA = 6;
private int typeCouleur = -1;

public ImagePNG (Path cheminFichier) throws IOException {
	super(cheminFichier , "image/png") ; 
}

@Override
public Metadonnees extraireMetadonnees() throws IOException, FormatImageException {
	Metadonnees meta;
	 try (DataInputStream flux = new DataInputStream(
             new BufferedInputStream(Files.newInputStream(getCheminFichier())))) {
		 
		 for (int octet : SIGNATURE) {
				if (flux.readUnsignedByte() != octet) {
					throw new FormatImageException("Signature PNG invalide : " + getNom());
				}
		 }
		 
		 flux.readInt() ;// longueur du chunk IHDR 
		 byte[] type = new byte[4];
		 flux.readFully(type); 
		 if(! new String (type , StandardCharsets.US_ASCII).equals("IHDR")) {
			 throw new FormatImageException("Chunk IHDR absent : " + getNom()) ; 
		 }
		 
		 int largeur = flux.readInt();          
		 int hauteur = flux.readInt();          
		 int profondeur = flux.readUnsignedByte();   
		  typeCouleur = flux.readUnsignedByte(); 
		 boolean alpha = (typeCouleur == 4 || typeCouleur ==  TYPE_RGBA);
		  meta = new Metadonnees(largeur, hauteur, alpha);
		 meta.ajouterExif("Profondeur de bits", String.valueOf(profondeur));
		 meta.ajouterExif("Type de couleur PNG", String.valueOf(typeCouleur));
		 try {
				Metadata exif = ImageMetadataReader.readMetadata(getCheminFichier().toFile());
				LecteurExif.completer(exif, meta);
			} catch (ImageProcessingException e) {
				// pas de metadonnees EXIF exploitables
			}
			return meta;
	 }
	 }

@Override
public boolean estDissimulable() {
    try {
    	getMetadonnees();
        return  typeCouleur == TYPE_RGBA;
    } catch (IOException | FormatImageException e) {
        return false;
    }
}
}