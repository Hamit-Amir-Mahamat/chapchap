package fr.m2_srt_glsi.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class ChatTheme {

    public static final Color FOND       = new Color(0xF8FAFC);
    public static final Color PANNEAU    = new Color(0xFFFFFF);
    public static final Color PRIMAIRE   = new Color(0x4F46E5);
    public static final Color PRIMAIRE_H = new Color(0x4338CA);
    public static final Color TEXTE      = new Color(0x0F172A);
    public static final Color TEXTE_2    = new Color(0x475569);
    public static final Color TEXTE_MUET = new Color(0x94A3B8);
    public static final Color BORDURE    = new Color(0xE2E8F0);
    public static final Color VERT       = new Color(0x10B981);

    public static final Font POLICE        = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font POLICE_GRAS   = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font POLICE_TITRE  = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font POLICE_PETITE = new Font("Segoe UI", Font.PLAIN, 11);

    private static final Color[] COULEURS_AVATAR = {
            new Color(0x4F46E5), new Color(0x0891B2), new Color(0x059669),
            new Color(0xD97706), new Color(0xDC2626), new Color(0x7C3AED),
            new Color(0x0EA5E9), new Color(0xDB2777)
    };

    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");

    private ChatTheme() {}

    public static JFrame creerFenetre(String titre) {
        JFrame f = new JFrame(titre);
        f.setSize(760, 640);
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.getContentPane().setBackground(FOND);
        return f;
    }

    public static JPanel creerEntete(String titre, String sousTitre) {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setBackground(PANNEAU);
        entete.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDURE),
                new EmptyBorder(16, 22, 16, 22)));

        JPanel gauche = new JPanel();
        gauche.setLayout(new BoxLayout(gauche, BoxLayout.Y_AXIS));
        gauche.setOpaque(false);

        JLabel app = new JLabel(titre);
        app.setFont(POLICE_TITRE);
        app.setForeground(TEXTE);
        gauche.add(app);

        if (sousTitre != null) {
            JLabel s = new JLabel(sousTitre);
            s.setFont(POLICE_PETITE);
            s.setForeground(TEXTE_MUET);
            s.setBorder(new EmptyBorder(2, 0, 0, 0));
            gauche.add(s);
        }

        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        droite.setOpaque(false);
        droite.add(new PointStatut());
        JLabel statut = new JLabel("En ligne");
        statut.setFont(POLICE_PETITE);
        statut.setForeground(TEXTE_2);
        droite.add(statut);

        entete.add(gauche, BorderLayout.WEST);
        entete.add(droite, BorderLayout.EAST);
        return entete;
    }

    public static ChatArea creerZoneChat() {
        return new ChatArea();
    }

    public static JTextField creerChampSaisie() {
        JTextField champ = new JTextField();
        champ.setFont(POLICE);
        champ.setForeground(TEXTE);
        champ.setBackground(FOND);
        champ.setBorder(BorderFactory.createCompoundBorder(
                new BordureArrondie(12, BORDURE),
                new EmptyBorder(11, 16, 11, 16)));
        return champ;
    }

    public static JButton creerBouton(String texte) {
        BoutonArrondi b = new BoutonArrondi(texte);
        b.setFont(POLICE_GRAS);
        b.setForeground(Color.WHITE);
        b.setBackground(PRIMAIRE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(11, 24, 11, 24));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JPanel creerBarreSaisie(JTextField champ, JButton bouton) {
        JPanel barre = new JPanel(new BorderLayout(10, 0));
        barre.setBackground(PANNEAU);
        barre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDURE),
                new EmptyBorder(14, 20, 14, 20)));
        barre.add(champ, BorderLayout.CENTER);
        barre.add(bouton, BorderLayout.EAST);
        return barre;
    }

    public static void afficherMessage(ChatArea zone, String auteur, String message, boolean estMoi) {
        zone.afficherMessage(auteur, message, estMoi);
    }

    public static void afficherSysteme(ChatArea zone, String message) {
        zone.afficherSysteme(message);
    }

    public static String demanderPseudo(String architecture) {
        JTextField champ = new JTextField(18);
        champ.setFont(POLICE);
        champ.setBorder(BorderFactory.createCompoundBorder(
                new BordureArrondie(10, BORDURE),
                new EmptyBorder(10, 14, 10, 14)));

        JPanel panneau = new JPanel(new BorderLayout(0, 10));
        panneau.setBackground(PANNEAU);
        JLabel label = new JLabel("Pseudo pour rejoindre le salon " + architecture);
        label.setFont(POLICE);
        label.setForeground(TEXTE_2);
        panneau.add(label, BorderLayout.NORTH);
        panneau.add(champ, BorderLayout.CENTER);

        int reponse = JOptionPane.showConfirmDialog(
                null, panneau, "ChapChap - Connexion",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (reponse != JOptionPane.OK_OPTION) System.exit(0);

        String pseudo = champ.getText().trim();
        return pseudo.isEmpty() ? "Invite" : pseudo;
    }

    private static Color couleurAvatar(String pseudo) {
        int h = Math.abs(pseudo.hashCode());
        return COULEURS_AVATAR[h % COULEURS_AVATAR.length];
    }

    private static String echapperHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static class ChatArea extends JPanel {

        private final JPanel contenu;
        private final JScrollPane scroll;

        public ChatArea() {
            super(new BorderLayout());
            setBackground(FOND);

            contenu = new JPanel();
            contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
            contenu.setBackground(FOND);
            contenu.setBorder(new EmptyBorder(20, 22, 20, 22));

            JPanel wrapper = new JPanel(new BorderLayout());
            wrapper.setBackground(FOND);
            wrapper.add(contenu, BorderLayout.NORTH);

            scroll = new JScrollPane(wrapper);
            scroll.setBorder(BorderFactory.createEmptyBorder());
            scroll.getViewport().setBackground(FOND);
            scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            scroll.getVerticalScrollBar().setUI(new ScrollBarMinimaliste());
            scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));

            add(scroll, BorderLayout.CENTER);
        }

        public void afficherMessage(String auteur, String message, boolean estMoi) {
            SwingUtilities.invokeLater(() -> {
                contenu.add(creerLigne(auteur, message, estMoi));
                contenu.add(Box.createRigidArea(new Dimension(0, 8)));
                rafraichirEtDefiler();
            });
        }

        public void afficherSysteme(String message) {
            SwingUtilities.invokeLater(() -> {
                JPanel ligne = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
                ligne.setOpaque(false);
                ligne.setAlignmentX(Component.LEFT_ALIGNMENT);
                ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

                JLabel l = new JLabel(message);
                l.setFont(POLICE_PETITE.deriveFont(Font.ITALIC));
                l.setForeground(TEXTE_MUET);
                ligne.add(l);

                contenu.add(ligne);
                contenu.add(Box.createRigidArea(new Dimension(0, 6)));
                rafraichirEtDefiler();
            });
        }

        private JPanel creerLigne(String auteur, String message, boolean estMoi) {
            JPanel ligne = new JPanel(new BorderLayout());
            ligne.setOpaque(false);
            ligne.setAlignmentX(Component.LEFT_ALIGNMENT);

            Bulle bulle = new Bulle(auteur, message, estMoi);

            if (estMoi) {
                JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
                droite.setOpaque(false);
                droite.add(bulle);
                ligne.add(droite, BorderLayout.EAST);
            } else {
                JPanel gauche = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
                gauche.setOpaque(false);
                gauche.add(new Avatar(auteur));
                gauche.add(bulle);
                ligne.add(gauche, BorderLayout.WEST);
            }

            ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, ligne.getPreferredSize().height));
            return ligne;
        }

        private void rafraichirEtDefiler() {
            contenu.revalidate();
            contenu.repaint();
            SwingUtilities.invokeLater(() -> {
                JScrollBar bar = scroll.getVerticalScrollBar();
                bar.setValue(bar.getMaximum());
            });
        }
    }

    private static class Bulle extends JPanel {

        private static final int LARGEUR_MAX = 320;
        private final Color fond;
        private final boolean estMoi;

        Bulle(String auteur, String message, boolean estMoi) {
            this.estMoi = estMoi;
            this.fond = estMoi ? PRIMAIRE : PANNEAU;

            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(10, 14, 10, 14));

            Color couleurTexte = estMoi ? Color.WHITE : TEXTE;
            Color couleurMeta = estMoi ? new Color(255, 255, 255, 190) : TEXTE_MUET;

            if (!estMoi) {
                JLabel labelAuteur = new JLabel(auteur);
                labelAuteur.setFont(new Font("Segoe UI", Font.BOLD, 12));
                labelAuteur.setForeground(couleurAvatar(auteur));
                labelAuteur.setAlignmentX(Component.LEFT_ALIGNMENT);
                labelAuteur.setBorder(new EmptyBorder(0, 0, 4, 0));
                add(labelAuteur);
            }

            FontMetrics fm = getFontMetrics(POLICE);
            int largeurTexte = fm.stringWidth(message);
            int largeur = Math.min(largeurTexte + 4, LARGEUR_MAX - 28);
            String html = "<html><div style='width:" + largeur + "px;'>"
                    + echapperHtml(message) + "</div></html>";

            JLabel labelMsg = new JLabel(html);
            labelMsg.setFont(POLICE);
            labelMsg.setForeground(couleurTexte);
            labelMsg.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(labelMsg);

            JLabel labelHeure = new JLabel(LocalTime.now().format(HEURE));
            labelHeure.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            labelHeure.setForeground(couleurMeta);
            labelHeure.setAlignmentX(estMoi ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
            labelHeure.setBorder(new EmptyBorder(4, 0, 0, 0));
            add(labelHeure);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int r = 18;

            if (!estMoi) {
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fillRoundRect(0, 2, w, h, r, r);
            }

            g2.setColor(fond);
            g2.fillRoundRect(0, 0, w, h, r, r);

            if (!estMoi) {
                g2.setColor(BORDURE);
                g2.drawRoundRect(0, 0, w - 1, h - 1, r, r);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class Avatar extends JComponent {

        private static final int TAILLE = 38;
        private final char initiale;
        private final Color couleur;

        Avatar(String pseudo) {
            this.initiale = pseudo.isEmpty() ? '?' : Character.toUpperCase(pseudo.charAt(0));
            this.couleur = couleurAvatar(pseudo);
            Dimension d = new Dimension(TAILLE, TAILLE);
            setPreferredSize(d);
            setMaximumSize(d);
            setMinimumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(couleur);
            g2.fillOval(0, 0, TAILLE, TAILLE);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            FontMetrics fm = g2.getFontMetrics();
            String s = String.valueOf(initiale);
            int x = (TAILLE - fm.stringWidth(s)) / 2;
            int y = (TAILLE - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(s, x, y);

            g2.dispose();
        }
    }

    private static class PointStatut extends JComponent {
        PointStatut() {
            Dimension d = new Dimension(10, 10);
            setPreferredSize(d);
            setMaximumSize(d);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(VERT);
            g2.fillOval(0, 0, 10, 10);
            g2.dispose();
        }
    }

    private static class BoutonArrondi extends JButton {
        BoutonArrondi(String texte) {
            super(texte);
            setContentAreaFilled(false);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { setBackground(PRIMAIRE_H); }
                @Override public void mouseExited(MouseEvent e)  { setBackground(PRIMAIRE); }
            });
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class BordureArrondie extends AbstractBorder {
        private final int rayon;
        private final Color couleur;
        BordureArrondie(int rayon, Color couleur) {
            this.rayon = rayon;
            this.couleur = couleur;
        }
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(couleur);
            g2.drawRoundRect(x, y, w - 1, h - 1, rayon, rayon);
            g2.dispose();
        }
        @Override
        public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
    }

    private static class ScrollBarMinimaliste extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xCBD5E1);
            trackColor = FOND;
        }
        @Override
        protected JButton createDecreaseButton(int orientation) { return invisible(); }
        @Override
        protected JButton createIncreaseButton(int orientation) { return invisible(); }
        private JButton invisible() {
            JButton b = new JButton();
            Dimension d = new Dimension(0, 0);
            b.setPreferredSize(d);
            b.setMinimumSize(d);
            b.setMaximumSize(d);
            return b;
        }
        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
            g2.dispose();
        }
        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(FOND);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }
}
