package fr.m2_srt_glsi.rmi;

import fr.m2_srt_glsi.ui.ChatTheme;

import javax.swing.*;
import java.awt.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

public class RMIChatClient {

    private final ChatRemote service;
    private final String pseudo;
    private final ChatTheme.ChatArea zoneChat;
    private int dernierIndex = 0;

    public RMIChatClient(ChatRemote service, String pseudo, ChatTheme.ChatArea zoneChat) {
        this.service = service;
        this.pseudo = pseudo;
        this.zoneChat = zoneChat;
    }

    private void envoyer(String message) {
        if (message.isBlank()) return;
        try {
            service.envoyer(pseudo, message);
        } catch (Exception e) {
            ChatTheme.afficherSysteme(zoneChat, "Erreur d'envoi : " + e.getMessage());
        }
    }

    private void rafraichir() {
        try {
            List<String> nouveaux = service.recupererDepuis(dernierIndex);
            for (String ligne : nouveaux) {
                int sep = ligne.indexOf("::");
                if (sep < 0) continue;
                String auteur = ligne.substring(0, sep);
                String message = ligne.substring(sep + 2);
                ChatTheme.afficherMessage(zoneChat, auteur, message, auteur.equals(pseudo));
            }
            dernierIndex = service.taille();
        } catch (Exception e) {
            // Le serveur peut etre temporairement indisponible
        }
    }

    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", RMIChatServer.PORT);
            ChatRemote service = (ChatRemote) registry.lookup(RMIChatServer.NOM_SERVICE);

            String pseudo = ChatTheme.demanderPseudo("RMI");

            JFrame fenetre = ChatTheme.creerFenetre("ChapChap RMI - " + pseudo);
            ChatTheme.ChatArea zoneChat = ChatTheme.creerZoneChat();
            JTextField champSaisie = ChatTheme.creerChampSaisie();
            JButton boutonEnvoyer = ChatTheme.creerBouton("Envoyer");

            RMIChatClient client = new RMIChatClient(service, pseudo, zoneChat);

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
            fenetre.add(ChatTheme.creerEntete("ChapChap RMI", "Salon de discussion via Remote Method Invocation"), BorderLayout.NORTH);
            fenetre.add(zoneChat, BorderLayout.CENTER);
            fenetre.add(ChatTheme.creerBarreSaisie(champSaisie, boutonEnvoyer), BorderLayout.SOUTH);
            fenetre.setVisible(true);

            ChatTheme.afficherSysteme(zoneChat, pseudo + " a rejoint le salon");

            Timer timer = new Timer(1000, e -> client.rafraichir());
            timer.start();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Impossible de se connecter au serveur RMI :\n" + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
