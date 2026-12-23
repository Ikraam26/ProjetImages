package exploration;

import java.nio.file.Path;
/**
 * filte qui decide si un fichier doit etre retenu lors de l exploration */

public interface Filtre {
	/**
	 *  indique si le fichier est accepté ou pas */
	boolean accepter(Path chemin);
}