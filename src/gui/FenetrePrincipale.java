package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

import exception.FormatImageException;
import exception.SteganographieException;
import exploration.ExplorateurDossier;
import exploration.FabriqueImage;
import exploration.FiltreImage;
import modele.Image;
import modele.Metadonnees;
import steganographie.HistoriqueSteganographie;
import steganographie.Steganographie;

/**
 * Fenetre principale : exploration d'un dossier (ou choix d'un fichier),
 * apercu et metadonnees de l'image selectionnee, stéganographie et historique.
 * <p>
 * Organisation : en-tete en haut, table des images et details a gauche,
 * apercu a droite, barre de statut en bas.
 */
public class FenetrePrincipale extends JFrame {
	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
	private static final String TEXTE_ACCUEIL =
			"Ouvrez un dossier ou un fichier,\npuis sélectionnez une image\npour voir ses métadonnées.";

	private final ModeleTableImages modeleTable = new ModeleTableImages();
	private final JTable table = new JTable(modeleTable);
	private final PanneauApercu apercu = new PanneauApercu();
	private final JEditorPane details = new JEditorPane("text/html", "");
	private final JLabel statut = new JLabel("Choisissez un dossier ou un fichier");
	private final JButton boutonDossier = new JButton("Ouvrir un dossier…");
	private final JButton boutonFichier = new JButton("Ouvrir un fichier…");
	private final JButton boutonCacher = new JButton("Cacher un texte");
	private final JButton boutonExtraire = new JButton("Extraire un texte");
	private final JButton boutonHistorique = new JButton("Historique");

	public FenetrePrincipale() {
		super("Métadonnées d'images et stéganographie");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		construireInterface();
		configurerActions();
		chargerHistorique();
		afficherMessage(TEXTE_ACCUEIL);
		mettreAJourBoutons();
		setMinimumSize(new Dimension(900, 580));
		setSize(1240, 780);
		setLocationRelativeTo(null);
	}

	// ---------------------------------------------------------------- apparence

	/** Cree et assemble les composants. */
	private void construireInterface() {
		JPanel barre = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
		barre.add(boutonDossier);
		barre.add(boutonFichier);
		barre.add(boutonCacher);
		barre.add(boutonExtraire);
		barre.add(boutonHistorique);

		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.setRowHeight(28);
		table.setShowVerticalLines(false);
		table.setGridColor(new Color(0xE5E7EB));
		table.setFillsViewportHeight(true);
		table.getTableHeader().setReorderingAllowed(false);
		int[] largeurs = {190, 60, 75, 140, 190, 110};
		for (int i = 0; i < largeurs.length; i++) {
			table.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
		}
		JScrollPane defilementTable = new JScrollPane(table);
		defilementTable.setBorder(BorderFactory.createTitledBorder("Images"));

		details.setEditable(false);
		JScrollPane defilementDetails = new JScrollPane(details);
		defilementDetails.setBorder(BorderFactory.createTitledBorder("Détails"));

		// a gauche la liste puis les details, a droite l'apercu
		JSplitPane gauche = new JSplitPane(JSplitPane.VERTICAL_SPLIT, defilementTable, defilementDetails);
		gauche.setDividerLocation(260);
		gauche.setResizeWeight(0.4);
		gauche.setBorder(null);
		JSplitPane principal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, gauche, apercu);
		principal.setDividerLocation(700);
		principal.setResizeWeight(0.55);
		principal.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

		statut.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

		add(barre, BorderLayout.NORTH);
		add(principal, BorderLayout.CENTER);
		add(statut, BorderLayout.SOUTH);
	}

	// ------------------------------------------------------------------ actions

	/** Associe les actions aux composants. */
	private void configurerActions() {
		boutonDossier.addActionListener(e -> choisirDossier());
		boutonFichier.addActionListener(e -> choisirFichier());
		boutonCacher.addActionListener(e -> cacherTexte());
		boutonExtraire.addActionListener(e -> extraireTexte());
		boutonHistorique.addActionListener(e -> afficherHistorique());

		// reagit a chaque changement de ligne selectionnee dans la table
		table.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				selectionChangee();
			}
		});
	}

	/** @return l'image de la ligne selectionnee, ou null s'il n'y en a pas */
	private Image imageSelectionnee() {
		int ligne = table.getSelectedRow();
		return ligne < 0 ? null : modeleTable.getImage(ligne);
	}

	private void selectionChangee() {
		Image image = imageSelectionnee();
		if (image == null) {
			apercu.effacer();
			afficherMessage(TEXTE_ACCUEIL);
		} else {
			afficherDetails(image);
			apercu.afficher(image.getCheminFichier());
		}
		mettreAJourBoutons();
	}

	/** Cacher / extraire ne sont possibles que sur un PNG avec alpha selectionne. */
	private void mettreAJourBoutons() {
		Image image = imageSelectionnee();
		boolean possible = image != null && image.estDissimulable();
		boutonCacher.setEnabled(possible);
		boutonExtraire.setEnabled(possible);
	}

	private void choisirDossier() {
		JFileChooser selecteur = new JFileChooser(".");
		selecteur.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		if (selecteur.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
			explorer(selecteur.getSelectedFile().toPath());
		}
	}

	private void choisirFichier() {
		JFileChooser selecteur = new JFileChooser(".");
		selecteur.setFileFilter(new FileNameExtensionFilter("Images PNG / JPEG", "png", "jpg", "jpeg"));
		if (selecteur.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
			File fichier = selecteur.getSelectedFile();
			try {
				// PNG ou JPEG selon le vrai type du fichier
				Image image = FabriqueImage.creer(fichier.toPath());
				List<Image> liste = new ArrayList<>();
				liste.add(image);
				modeleTable.setImages(liste);
				// selectionner la ligne declenche l'affichage de l'apercu et des details
				table.setRowSelectionInterval(0, 0);
				statut.setText("1 image : " + fichier.getAbsolutePath());
			} catch (FormatImageException e) {
				JOptionPane.showMessageDialog(this, e.getMessage(), "Fichier invalide", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	/**
	 * Lance l'exploration dans un thread a part (SwingWorker) pour ne pas
	 * figer la fenetre sur un gros dossier.
	 */
	private void explorer(Path racine) {
		boutonDossier.setEnabled(false);
		boutonFichier.setEnabled(false);
		statut.setText("Exploration de " + racine + " …");
		afficherMessage(TEXTE_ACCUEIL);
		ExplorateurDossier explorateur = new ExplorateurDossier(new FiltreImage());

		new SwingWorker<ArrayList<Image>, Void>() {
			@Override
			protected ArrayList<Image> doInBackground() {
				return explorateur.explorer(racine);
			}

			@Override
			protected void done() {
				try {
					ArrayList<Image> images = get();
					modeleTable.setImages(images);
					ArrayList<String> erreurs = explorateur.getErreurs();
					statut.setText(images.size() + " image(s) trouvée(s), "
							+ erreurs.size() + " erreur(s) - " + racine.toAbsolutePath());
					if (!erreurs.isEmpty()) {
						afficherMessage("Erreurs rencontrées :\n\n" + String.join("\n", erreurs));
					}
				} catch (InterruptedException | ExecutionException e) {
					statut.setText("Erreur pendant l'exploration : " + e.getMessage());
				} finally {
					boutonDossier.setEnabled(true);
					boutonFichier.setEnabled(true);
				}
			}
		}.execute();
	}

	/** Remplit la zone de details avec les informations de l'image. */
	private void afficherDetails(Image image) {
		StringBuilder html = new StringBuilder("<table>");
		ajouterLigne(html, "Nom", image.getNom());
		ajouterLigne(html, "Chemin", image.getCheminFichier().toAbsolutePath().toString());
		ajouterLigne(html, "Type", image.getTypeMime());
		ajouterLigne(html, "Taille", image.getTailleFormatee());
		ajouterLigne(html, "Modifié le", image.getDateModif().format(FORMAT_DATE));
		try {
			// une ligne "cle : valeur" par metadonnee
			for (String ligne : image.getMetadonnees().toString().split("\n")) {
				String[] parties = ligne.split(" : ", 2);
				if (parties.length == 2) {
					ajouterLigne(html, parties[0], parties[1]);
				}
			}
			ajouterLigne(html, "Dissimulation", image.estDissimulable() ? "possible" : "impossible");
		} catch (IOException | FormatImageException e) {
			ajouterLigne(html, "Métadonnées", "illisibles : " + e.getMessage());
		}
		afficherHtml(html.append("</table>").toString());
	}

	private void ajouterLigne(StringBuilder html, String libelle, String valeur) {
		html.append("<tr><td valign='top'><font color='#6B7280'>").append(echapper(libelle))
				.append("</font></td><td>").append(echapper(valeur.trim())).append("</td></tr>");
	}

	/** Affiche un texte simple (accueil, erreurs). */
	private void afficherMessage(String texte) {
		afficherHtml(echapper(texte).replace("\n", "<br>"));
	}

	private void afficherHtml(String contenu) {
		details.setText("<html><body style='font-family:sans-serif; margin:6px'>" + contenu + "</body></html>");
		details.setCaretPosition(0);
	}

	/** Empeche un nom de fichier ou une metadonnee d'etre lu comme du HTML. */
	private static String echapper(String texte) {
		return texte.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}

	// ------------------------------------------------------------ steganographie

	/** Cache un texte dans l'image selectionnee, puis memorise l'image dans l'historique. */
	private void cacherTexte() {
		int ligne = table.getSelectedRow();
		if (ligne < 0) {
			afficherInfo("Sélectionnez d'abord une image.");
			return;
		}
		Image image = modeleTable.getImage(ligne);

		long capacite;
		try {
			Metadonnees meta = image.getMetadonnees();
			capacite = Steganographie.capaciteMax(meta.getLargeur(), meta.getHauteur());
		} catch (IOException | FormatImageException e) {
			afficherErreur("Métadonnées illisibles : " + e.getMessage());
			return;
		}

		JTextArea saisie = new JTextArea(6, 38);
		saisie.setLineWrap(true);
		saisie.setWrapStyleWord(true);
		JPanel entete = new JPanel(new GridLayout(0, 1, 0, 2));
		entete.add(new JLabel("Texte ASCII à cacher dans : " + image.getNom()));
		entete.add(new JLabel("Capacité maximale : " + capacite + " caractères (sans accents)"));
		entete.add(new JLabel("Attention : le fichier image sera modifié."));
		JPanel contenu = new JPanel(new BorderLayout(0, 8));
		contenu.add(entete, BorderLayout.NORTH);
		contenu.add(new JScrollPane(saisie), BorderLayout.CENTER);

		int choix = JOptionPane.showConfirmDialog(this, contenu, "Cacher un texte",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (choix != JOptionPane.OK_OPTION) {
			return;
		}
		try {
			Steganographie.dissimuler(image, saisie.getText());
		} catch (SteganographieException | IOException e) {
			afficherErreur(e.getMessage());
			return;
		}
		enregistrerDansHistorique(image);
		actualiserLigne(ligne);
		statut.setText("Texte caché dans " + image.getNom());
		afficherInfo("Texte caché avec succès.");
	}

	/** Affiche le texte cache dans l'image selectionnee. */
	private void extraireTexte() {
		Image image = imageSelectionnee();
		if (image == null) {
			afficherInfo("Sélectionnez d'abord une image.");
			return;
		}
		try {
			String texte = Steganographie.extraire(image);
			JTextArea zone = new JTextArea(texte, 8, 40);
			zone.setEditable(false);
			zone.setLineWrap(true);
			zone.setWrapStyleWord(true);
			zone.setCaretPosition(0);
			JOptionPane.showMessageDialog(this, new JScrollPane(zone), "Message caché",
					JOptionPane.INFORMATION_MESSAGE);
		} catch (SteganographieException | IOException e) {
			// pas de message dans l'image, ou image illisible
			JOptionPane.showMessageDialog(this, e.getMessage(), "Extraction impossible",
					JOptionPane.WARNING_MESSAGE);
		}
	}

	/** Relit le fichier modifie : taille et date changent apres la dissimulation. */
	private void actualiserLigne(int ligne) {
		Image ancienne = modeleTable.getImage(ligne);
		try {
			Image nouvelle = FabriqueImage.creer(ancienne.getCheminFichier());
			modeleTable.remplacer(ligne, nouvelle);
			afficherDetails(nouvelle);
		} catch (FormatImageException e) {
			statut.setText("Image non rechargée : " + e.getMessage());
		}
	}

	// ---------------------------------------------------------------- historique

	/** Sauvegarde le chemin de l'image dans le fichier d'historique. */
	private void enregistrerDansHistorique(Image image) {
		try {
			HistoriqueSteganographie.enregistrer(image.getCheminFichier());
			chargerHistorique();
		} catch (IOException e) {
			JOptionPane.showMessageDialog(this,
					"Le texte est caché, mais l'historique n'a pas pu être sauvegardé :\n" + e.getMessage(),
					"Historique", JOptionPane.WARNING_MESSAGE);
		}
	}

	/** Relit l'historique sauvegarde pour remplir la colonne "Message caché". */
	private void chargerHistorique() {
		try {
			modeleTable.setHistorique(new HashSet<>(HistoriqueSteganographie.charger()));
		} catch (IOException e) {
			statut.setText("Historique illisible : " + e.getMessage());
		}
	}

	/** Liste les images de l'historique et propose de les afficher dans la table. */
	private void afficherHistorique() {
		List<String> chemins;
		try {
			chemins = HistoriqueSteganographie.charger();
		} catch (IOException e) {
			afficherErreur("Historique illisible : " + e.getMessage());
			return;
		}
		if (chemins.isEmpty()) {
			afficherInfo("L'historique est vide.");
			return;
		}
		JList<String> liste = new JList<>(chemins.toArray(new String[0]));
		JScrollPane defilement = new JScrollPane(liste);
		defilement.setPreferredSize(new Dimension(620, 260));
		String[] options = {"Afficher dans la table", "Fermer"};
		int choix = JOptionPane.showOptionDialog(this, defilement,
				"Historique : " + chemins.size() + " image(s)",
				JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[1]);
		if (choix == 0) {
			afficherImagesHistorique(chemins);
		}
	}

	private void afficherImagesHistorique(List<String> chemins) {
		List<Image> images = new ArrayList<>();
		int erreurs = 0;
		for (String chemin : chemins) {
			try {
				images.add(FabriqueImage.creer(Path.of(chemin)));
			} catch (FormatImageException e) {
				erreurs++;
			}
		}
		modeleTable.setImages(images);
		statut.setText(images.size() + " image(s) de l'historique" + (erreurs > 0 ? ", " + erreurs + " illisible(s)" : ""));
	}

	// ------------------------------------------------------------------- dialogues

	private void afficherInfo(String message) {
		JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
	}

	private void afficherErreur(String message) {
		JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
	}
}
