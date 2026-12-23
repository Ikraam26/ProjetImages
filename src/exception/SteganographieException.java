package exception;


/**
 * Exception levee lorsqu'un texte ne peut pas etre cache.
 */
public class SteganographieException extends Exception {
	private static final long serialVersionUID = 1L;

	/** @param message description du probleme */
	public SteganographieException(String message) {
		super(message);
	}
}
