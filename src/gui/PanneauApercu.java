package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingWorker;

/**
 * Panneau qui affiche l'apercu d'une image, mise a l'echelle de la zone disponible.
 * <p>
 * L'image est lue dans un thread a part (SwingWorker) pour ne pas figer la fenetre.
 * Un damier est dessine derriere l'image pour rendre sa transparence visible.
 */
public class PanneauApercu extends JPanel {
	private static final long serialVersionUID = 1L;
	private static final int MARGE = 8;
	private static final int CASE = 12;
	private static final Color DAMIER_CLAIR = new Color(0xFFFFFF);
	private static final Color DAMIER_FONCE = new Color(0xDDDDDD);
	private static final Color CONTOUR = new Color(0xCBD5E1);
	private static final String MESSAGE_VIDE = "Aucune image sélectionnée";

	private BufferedImage image;
	/** Derniere version reduite, gardee pour ne pas la recalculer a chaque dessin. */
	private BufferedImage miseAEchelle;
	private String message = MESSAGE_VIDE;
	private Path cheminCourant;
	private SwingWorker<BufferedImage, Void> chargement;

	public PanneauApercu() {
		setBackground(Color.WHITE);
		setBorder(BorderFactory.createTitledBorder("Aperçu"));
		setPreferredSize(new Dimension(360, 320));
	}

	/** Charge puis affiche l'image du fichier donne (a appeler depuis le thread graphique). */
	public void afficher(Path chemin) {
		annulerChargement();
		cheminCourant = chemin;
		image = null;
		miseAEchelle = null;
		message = "Chargement…";
		repaint();

		chargement = new SwingWorker<BufferedImage, Void>() {
			@Override
			protected BufferedImage doInBackground() throws IOException {
				return ImageIO.read(chemin.toFile());
			}

			@Override
			protected void done() {
				// resultat ignore si l'utilisateur a deja choisi une autre image
				if (isCancelled() || !chemin.equals(cheminCourant)) {
					return;
				}
				try {
					image = get();
					message = (image == null) ? "Aperçu impossible" : null;
				} catch (InterruptedException | ExecutionException e) {
					image = null;
					message = "Aperçu impossible";
				}
				miseAEchelle = null;
				repaint();
			}
		};
		chargement.execute();
	}

	/** Vide l'apercu. */
	public void effacer() {
		annulerChargement();
		cheminCourant = null;
		image = null;
		miseAEchelle = null;
		message = MESSAGE_VIDE;
		repaint();
	}

	private void annulerChargement() {
		if (chargement != null) {
			chargement.cancel(true);
			chargement = null;
		}
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Insets marges = getInsets();
		int zoneX = marges.left;
		int zoneY = marges.top;
		int zoneL = getWidth() - marges.left - marges.right;
		int zoneH = getHeight() - marges.top - marges.bottom;
		if (zoneL <= 0 || zoneH <= 0) {
			return;
		}
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			if (image == null) {
				dessinerMessage(g2, zoneX, zoneY, zoneL, zoneH);
				return;
			}
			// echelle <= 1 : on reduit l'image si besoin, on ne l'agrandit jamais
			double echelle = Math.min(1.0, Math.min(
					(double) (zoneL - 2 * MARGE) / image.getWidth(),
					(double) (zoneH - 2 * MARGE) / image.getHeight()));
			int l = Math.max(1, (int) Math.round(image.getWidth() * echelle));
			int h = Math.max(1, (int) Math.round(image.getHeight() * echelle));
			int x = zoneX + (zoneL - l) / 2;
			int y = zoneY + (zoneH - h) / 2;

			dessinerDamier(g2, x, y, l, h);
			// ecran Windows a 125 % ou 150 % : on prepare l'image a la resolution reelle
			// de l'ecran, sinon Java l'agrandit ensuite et elle devient floue
			double zoom = g2.getTransform().getScaleX();
			int pixelsL = Math.min(image.getWidth(), (int) Math.round(l * zoom));
			int pixelsH = Math.min(image.getHeight(), (int) Math.round(h * zoom));
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
			g2.drawImage(version(pixelsL, pixelsH), x, y, l, h, null);
			g2.setColor(CONTOUR);
			g2.drawRect(x - 1, y - 1, l + 1, h + 1);
		} finally {
			g2.dispose();
		}
	}

	private void dessinerMessage(Graphics2D g2, int x, int y, int l, int h) {
		if (message == null) {
			return;
		}
		g2.setColor(Color.GRAY);
		FontMetrics fm = g2.getFontMetrics();
		int tx = x + (l - fm.stringWidth(message)) / 2;
		int ty = y + (h + fm.getAscent() - fm.getDescent()) / 2;
		g2.drawString(message, tx, ty);
	}

	/** Damier gris et blanc, visible a travers les pixels transparents. */
	private void dessinerDamier(Graphics2D g2, int x, int y, int l, int h) {
		for (int j = 0; j < h; j += CASE) {
			for (int i = 0; i < l; i += CASE) {
				boolean clair = ((i / CASE) + (j / CASE)) % 2 == 0;
				g2.setColor(clair ? DAMIER_CLAIR : DAMIER_FONCE);
				g2.fillRect(x + i, y + j, Math.min(CASE, l - i), Math.min(CASE, h - j));
			}
		}
	}

	/** @return l'image reduite a la taille demandee (calculee une seule fois par taille) */
	private BufferedImage version(int l, int h) {
		if (image.getWidth() == l && image.getHeight() == h) {
			return image;
		}
		if (miseAEchelle == null || miseAEchelle.getWidth() != l || miseAEchelle.getHeight() != h) {
			BufferedImage courante = image;
			int largeurCourante = image.getWidth();
			int hauteurCourante = image.getHeight();
			// reduction par moities successives : plus lisse qu'une reduction en une fois
			while (largeurCourante / 2 >= l && hauteurCourante / 2 >= h) {
				largeurCourante /= 2;
				hauteurCourante /= 2;
				courante = redimensionner(courante, largeurCourante, hauteurCourante);
			}
			miseAEchelle = redimensionner(courante, l, h);
		}
		return miseAEchelle;
	}

	private static BufferedImage redimensionner(BufferedImage source, int l, int h) {
		BufferedImage cible = new BufferedImage(l, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = cible.createGraphics();
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g2.drawImage(source, 0, 0, l, h, null);
		g2.dispose();
		return cible;
	}
}
