package fr.m2_srt_glsi.soap;

import fr.m2_srt_glsi.ui.ChatTheme;
import jakarta.xml.ws.Service;

import javax.swing.*;
import javax.xml.namespace.QName;
import java.awt.*;
import java.net.URL;

public class SOAPChatClient {

    private static final String NAMESPACE = "http://chapchap.m2srtglsi.fr/";

    private final ChatSOAPService service;
    private final String pseudo;
    private final ChatTheme.ChatArea zoneChat;
    private int dernierIndex = 0;

    public SOAPChatClient(ChatSOAPService service, String pseudo, ChatTheme.ChatArea zoneChat) {
        this.service = service;
        this.pseudo = pseudo;
        this.zoneChat = zoneChat;
    }

    private void envoyer(String message) {
        try {
            service.envoyer(pseudo, message);
        } catch (Exception e) {
            ChatTheme.afficherSysteme(zoneChat, "Erreur d'envoi : " + e.getMessage());
        }
    }

    private void rafraichir() {
        try {
            String[] nouveaux = service.recupererDepuis(dernierIndex);
            for (String ligne : nouveaux) {
                int sep = ligne.indexOf("::");
                if (sep < 0) continue;
                String auteur = ligne.substring(0, sep);
                String message = ligne.substring(sep + 2);
                ChatTheme.afficherMessage(zoneChat, auteur, message, auteur.equals(pseudo));
            }
            dernierIndex = service.taille();
        } catch (Exception ignore) {}
    }

    public static void main(String[] args) {
        try {
            URL wsdl = new URL(SOAPChatServer.URL + "?wsdl");
            QName nomService = new QName(NAMESPACE, "ChatService");
            QName nomPort = new QName(NAMESPACE, "ChatPort");
            Service service = Service.create(wsdl, nomService);
            ChatSOAPService proxy = service.getPort(nomPort, ChatSOAPService.class);

            String pseudo = ChatTheme.demanderPseudo("SOAP");

            JFrame fenetre = ChatTheme.creerFenetre("ChapChap SOAP - " + pseudo);
            ChatTheme.ChatArea zoneChat = ChatTheme.creerZoneChat();
            JTextField champSaisie = ChatTheme.creerChampSaisie();
            JButton boutonEnvoyer = ChatTheme.creerBouton("Envoyer");

            SOAPChatClient client = new SOAPChatClient(proxy, pseudo, zoneChat);

            Runnable actionEnvoyer = () -> {
                String texte = champSaisie.getText().trim();
                if (!texte.isEmpty()) {
                    client.envoyer(texte);
                    champSaisie.setText("");
                }
            };

            boutonEnvoyer.addActionListener(e -> actionEnvoyer.run());
            champSaisie.addActionListener(e -> actionEnvoyer.run());

            fenetre.setLayout(new BorderLayout());
            fenetre.add(ChatTheme.creerEntete("ChapChap SOAP", "Salon de discussion via JAX-WS / XML"), BorderLayout.NORTH);
            fenetre.add(zoneChat, BorderLayout.CENTER);
            fenetre.add(ChatTheme.creerBarreSaisie(champSaisie, boutonEnvoyer), BorderLayout.SOUTH);
            fenetre.setVisible(true);

            ChatTheme.afficherSysteme(zoneChat, pseudo + " a rejoint le salon");

            Timer timer = new Timer(1000, e -> client.rafraichir());
            timer.start();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Impossible de se connecter au serveur SOAP :\n" + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
