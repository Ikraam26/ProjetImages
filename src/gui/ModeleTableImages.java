package gui;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.table.AbstractTableModel;

import modele.Image;
import steganographie.HistoriqueSteganographie;

/**
 * Modele de la table : une ligne par image trouvee.
 */
public class ModeleTableImages extends AbstractTableModel {
	private static final long serialVersionUID = 1L;
	private static final String[] COLONNES = {"Nom", "Type", "Taille", "Date", "Dossier", "Message caché"};
	private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	private List<Image> images = new ArrayList<>();
	/** Chemins (absolus, normalises) des images presentes dans l'historique. */
	private Set<String> historique = new HashSet<>();

	/** Remplace toutes les lignes de la table. */
	public void setImages(List<Image> nouvelles) {
		images = new ArrayList<>(nouvelles);
		fireTableDataChanged();
	}

	/** Remplace l'image d'une ligne (par exemple apres modification du fichier). */
	public void remplacer(int ligne, Image image) {
		images.set(ligne, image);
		fireTableRowsUpdated(ligne, ligne);
	}

	/** Met a jour la colonne "Message caché" sans toucher a la selection. */
	public void setHistorique(Set<String> chemins) {
		historique = new HashSet<>(chemins);
		if (!images.isEmpty()) {
			fireTableRowsUpdated(0, images.size() - 1);
		}
	}

	/** @return l'image affichee a la ligne donnee */
	public Image getImage(int ligne) {
		return images.get(ligne);
	}

	@Override
	public int getRowCount() {
		return images.size();
	}

	@Override
	public int getColumnCount() {
		return COLONNES.length;
	}

	@Override
	public String getColumnName(int colonne) {
		return COLONNES[colonne];
	}

	@Override
	public Object getValueAt(int ligne, int colonne) {
		Image image = images.get(ligne);
		switch (colonne) {
			case 0: return image.getNom();
			case 1: return image.getTypeMime().equals("image/png") ? "PNG" : "JPEG";
			case 2: return image.getTailleFormatee();
			case 3: return image.getDateModif().format(FORMAT_DATE);
			case 4: return image.getCheminFichier().toAbsolutePath().getParent();
			case 5: return historique.contains(
					HistoriqueSteganographie.normaliser(image.getCheminFichier())) ? "Oui" : "";
			default: return null;
		}
	}
}

