package gui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Point d'entree de l'interface graphique (java -jar gui.jar).
 */

public class GUI {
 
	private GUI() { }
 
	public static void main(String[] args) {
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception e) {
			// look and feel par defaut conserve
		}
		// toute la creation de l'interface se fait dans le thread graphique (EDT)
		SwingUtilities.invokeLater(() -> new FenetrePrincipale().setVisible(true));
	}
}
 