package modele;
import java.text.SimpleDateFormat  ; 

import java.util.Date ;
import java.util.TimeZone ;

import com.drew.lang.GeoLocation ; 
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifIFD0Directory;
import com.drew.metadata.exif.ExifSubIFDDirectory;
import com.drew.metadata.exif.GpsDirectory;

/**
 * Remplit un objet Metadonnees avec les informations EXIF lues
 * par la bibliotheque metadata-extractor (marque, modele, date, GPS).
 */

public class LecteurExif {
	private LecteurExif() { } //constructeur privé 
	

	/**
	 * @param source donnees lues par metadata-extractor
	 * @param meta   objet a completer (les infos absentes restent null)
	 */
	
	static void completer( Metadata source , Metadonnees meta) {
		ExifIFD0Directory ifd0 = source.getFirstDirectoryOfType(ExifIFD0Directory.class) ; 
		if (ifd0 != null) {
			meta.setMarque(ifd0.getString(ExifIFD0Directory.TAG_MAKE)) ; 
			meta.setModele(ifd0.getString(ExifIFD0Directory.TAG_MODEL));
		}
		ExifSubIFDDirectory sousIfd = source.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
		if (sousIfd != null) {
			// la date EXIF n'a pas de fuseau : on la lit et on l'affiche dans le meme
			// fuseau, sinon elle serait decalee (lue en UTC, affichee en heure locale)
			Date date = sousIfd.getDateOriginal(TimeZone.getDefault());
			if (date != null) {
				meta.setDatePrise(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(date));
			}
		}
		GpsDirectory gps = source.getFirstDirectoryOfType(GpsDirectory.class);
		if (gps != null) {
			GeoLocation position = gps.getGeoLocation();
			if (position != null && !position.isZero()) {
				meta.setGps(position.getLatitude(), position.getLongitude());
			}
		}
	}
}
