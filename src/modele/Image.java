package modele;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;
import exception.* ; 


/**
 * Represente un fichier image et ses informations principales.
 */

public abstract class Image {
	private Path cheminFichier ; 
	private long taille ; //la taille en octets sur le disque 
	private LocalDateTime dateModif ; 
	private String typeMime ;  // "image/png" ou "image/jpeg"
	private Metadonnees metadonnees;

	/**
	 * contructeur de la classe
	 * @param cheminFichier chemin du fichier
	 * @param typeMime type MIME du fichier
	 * @throws IOException si les infos du fichier sont illisibles
	 */
	
	public Image (Path cheminFichier , String typeMime )throws IOException {
		this.cheminFichier=cheminFichier; 
		 this.typeMime = typeMime;
		 this.taille=Files.size(cheminFichier);
		 this.dateModif=LocalDateTime.ofInstant(Files.getLastModifiedTime(cheminFichier).toInstant(),ZoneId.systemDefault()) ;
		 /** * demande le fuseau horaire utilise par l'ordinateur*/
		 
	}
	/** Lit les metadonnees dans le fichier (specifique a chaque format). */
	public abstract  Metadonnees extraireMetadonnees() throws IOException , FormatImageException ; 
	/** @return les metadonnees, lues une seule fois puis gardees en memoire */
	 public Metadonnees getMetadonnees() throws IOException, FormatImageException {
	        if (metadonnees == null) {
	            metadonnees = extraireMetadonnees();  
	        }
	        return metadonnees;
	    }

	 /** @return true si un texte peut etre cache dans cette image (faux par defaut) */
	 public boolean estDissimulable() {
	        return false;
	    }
	 
	 /** @return la taille lisible : octets, Ko ou Mo */
	 public String getTailleFormatee() {
		 if(taille<1024)return taille + " o" ;
		 if (taille<1024*1024) return String.format("%.0f Ko", taille/1024.0) ; 
		 return String.format(Locale.FRANCE, "%.1f Mo", taille / (1024.0 * 1024.0));
	 }
	 
	 public String getNom() {return cheminFichier.getFileName().toString() ; }
	 public Path getCheminFichier() {return cheminFichier ; }
	 public LocalDateTime getDateModif() {return dateModif ; }
	 public String getTypeMime() { return typeMime ; }
	 
	 @Override
	 public String toString() {
	        return getNom() + " (" + typeMime + ", " + getTailleFormatee() + ")";
	    }
}
