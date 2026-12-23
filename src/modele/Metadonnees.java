package modele;

import java.util.Collections;
import java.util.Locale;
import java.util.Map ; 
import java.util.LinkedHashMap ; 
//pour afficher les informations exif dans l'ordre 

/**
 * Metadonnees principales d'une image : dimensions, presence d'alpha,
 * informations EXIF (marque, modele, date, GPS) et autres proprietes.
 */

public class Metadonnees {
	private final int largeur ; 
	private final int hauteur ; 
	private final boolean alpha ; 
	private String marque ; 
	private String modele ; 
	private String datePrise ; 
	private Double latitude ; 
	private Double longitude ; 
	private final  Map<String , String > exif = new LinkedHashMap<>();
	
	/**
	 * @param largeur largeur en pixels
	 * @param hauteur hauteur en pixels
	 * @param alpha   true si l'image possede une composante de transparence
	 */
	
	public Metadonnees (int largeur , int hauteur, boolean alpha ) {
		this.largeur = largeur ; 
		 this.hauteur = hauteur;
	     this.alpha = alpha; 
	    
	}
	/** @return true si latitude et longitude sont connues */
	public boolean aGps() {
		return latitude!=null && longitude!=null ;
	}
	
	/** Ajoute une information supplementaire (cle / valeur). */
	public void ajouterExif(String cle , String value) {
		exif.put(cle, value) ; 
	}
	
	public void setGps(double  latitude , double  longitude) {
		 this.latitude = latitude;
	        this.longitude = longitude;
		
	}
	
	public int getLargeur() { return largeur; }
    public int getHauteur() { return hauteur; }
    public boolean isAlpha() { return alpha; }
    public String getMarque() { return marque; }
    public String getModele() { return modele; }
    public String getDatePrise() { return datePrise; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    
    /** @return vue en lecture seule des informations supplementaires et empeche la modification depuis l'exterieur  */
    public Map<String , String> getExif(){
    	return Collections.unmodifiableMap(exif) ; 
    
    }
    
    public void setMarque(String marque) { this.marque = marque; }
    public void setModele(String modele) { this.modele = modele; }
    public void setDatePrise(String datePrise) { this.datePrise = datePrise; }
    
    public String toString() {
    	StringBuilder texte= new StringBuilder() ; 
    	texte.append("Dimensions : ").append(largeur).append(" x ").append(hauteur).append(" pixels \n");
    	texte.append("Transparence (alpha) : ").append(alpha ? "oui" : "non").append("\n")  ; 
    	if (marque !=null ) texte.append("Marque : ").append(marque).append("\n") ; 
    	 if (modele != null) texte.append("Modèle : ").append(modele).append("\n");
    	 if (datePrise != null) texte.append("Date de prise : ").append(datePrise).append("\n");
         if (aGps()) {
             // 6 decimales (precision d'environ 10 cm), point decimal quelle que soit la langue
             texte.append("GPS : ").append(String.format(Locale.ROOT, "%.6f, %.6f", latitude, longitude))
                  .append("\n");
         }
         for(Map.Entry<String , String>  entry : exif.entrySet() ) {
        	 texte.append(entry.getKey()).append(" : ").append(entry.getValue()).append("\n");
         }
         
         return texte.toString();
    }
}


