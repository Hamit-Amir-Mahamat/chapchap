package fr.m2_srt_glsi.rpc;

import fr.m2_srt_glsi.ui.ChatTheme;
import org.apache.xmlrpc.client.XmlRpcClient;
import org.apache.xmlrpc.client.XmlRpcClientConfigImpl;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class RPCChatClient {

    private final XmlRpcClient client;
    private final String pseudo;
    private final ChatTheme.ChatArea zoneChat;
    private int dernierIndex = 0;

    public RPCChatClient(XmlRpcClient client, String pseudo, ChatTheme.ChatArea zoneChat) {
        this.client = client;
        this.pseudo = pseudo;
        this.zoneChat = zoneChat;
    }

    private void envoyer(String message) {
        try {
            client.execute("Chat.envoyer", new Object[]{pseudo, message});
        } catch (Exception e) {
            ChatTheme.afficherSysteme(zoneChat, "Erreur d'envoi : " + e.getMessage());
        }
    }

    private void rafraichir() {
        try {
            Object resultat = client.execute("Chat.recupererDepuis", new Object[]{dernierIndex});
            if (resultat instanceof Object[] tableau) {
                for (Object o : tableau) {
                    String ligne = o.toString();
                    int sep = ligne.indexOf("::");
                    if (sep < 0) continue;
                    String auteur = ligne.substring(0, sep);
                    String message = ligne.substring(sep + 2);
                    ChatTheme.afficherMessage(zoneChat, auteur, message, auteur.equals(pseudo));
                }
                dernierIndex += tableau.length;
            }
        } catch (Exception ignore) {}
    }

    public static void main(String[] args) {
        try {
            XmlRpcClientConfigImpl config = new XmlRpcClientConfigImpl();
            config.setServerURL(new URL("http://localhost:" + RPCChatServer.PORT + "/"));
            config.setEnabledForExtensions(true);
            config.setContentLengthOptional(false);

            XmlRpcClient client = new XmlRpcClient();
            client.setConfig(config);

            String pseudo = ChatTheme.demanderPseudo("XML-RPC");

            JFrame fenetre = ChatTheme.creerFenetre("ChapChap XML-RPC - " + pseudo);
            ChatTheme.ChatArea zoneChat = ChatTheme.creerZoneChat();
            JTextField champSaisie = ChatTheme.creerChampSaisie();
            JButton boutonEnvoyer = ChatTheme.creerBouton("Envoyer");

            RPCChatClient appli = new RPCChatClient(client, pseudo, zoneChat);

            Runnable actionEnvoyer = () -> {
                String texte = champSaisie.getText().trim();
                if (!texte.isEmpty()) {
                    appli.envoyer(texte);
                    champSaisie.setText("");
                }
            };

            boutonEnvoyer.addActionListener(e -> actionEnvoyer.run());
            champSaisie.addActionListener(e -> actionEnvoyer.run());

            fenetre.setLayout(new BorderLayout());
            fenetre.add(ChatTheme.creerEntete("ChapChap XML-RPC", "Salon de discussion via Apache XML-RPC"), BorderLayout.NORTH);
            fenetre.add(zoneChat, BorderLayout.CENTER);
            fenetre.add(ChatTheme.creerBarreSaisie(champSaisie, boutonEnvoyer), BorderLayout.SOUTH);
            fenetre.setVisible(true);

            ChatTheme.afficherSysteme(zoneChat, pseudo + " a rejoint le salon");

            Timer timer = new Timer(1000, e -> appli.rafraichir());
            timer.start();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Impossible de se connecter au serveur XML-RPC :\n" + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
