package exception;

/**
 * exception levee lorsqu u n fichier nest pas une image valide
 */
public class FormatImageException extends Exception {
	private static final long serialVersionUID = 1L;
	/**
	 * cree l exception avec un message d erreur
	 * @param message description du probleme
	 */
	public FormatImageException ( String message ) {
		super(message) ; 
		
	}

}
