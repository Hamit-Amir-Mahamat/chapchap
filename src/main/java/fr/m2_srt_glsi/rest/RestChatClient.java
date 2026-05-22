package fr.m2_srt_glsi.rest;

import fr.m2_srt_glsi.ui.ChatTheme;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class RestChatClient {

    private static final String BASE = "http://localhost:" + RestChatServer.PORT;

    private final HttpClient http = HttpClient.newHttpClient();
    private final String pseudo;
    private final ChatTheme.ChatArea zoneChat;
    private int dernierIndex = 0;

    public RestChatClient(String pseudo, ChatTheme.ChatArea zoneChat) {
        this.pseudo = pseudo;
        this.zoneChat = zoneChat;
    }

    private void envoyer(String message) {
        String json = "{\"auteur\":\"" + echapper(pseudo)
                + "\",\"message\":\"" + echapper(message) + "\"}";
        HttpRequest requete = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/messages"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();
        try {
            http.send(requete, HttpResponse.BodyHandlers.discarding());
        } catch (Exception e) {
            ChatTheme.afficherSysteme(zoneChat, "Erreur d'envoi : " + e.getMessage());
        }
    }

    private void rafraichir() {
        try {
            HttpRequest requete = HttpRequest.newBuilder()
                    .uri(URI.create(BASE + "/api/messages?from=" + dernierIndex))
                    .GET().build();
            HttpResponse<String> reponse = http.send(requete, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            List<String[]> nouveaux = parser(reponse.body());
            for (String[] m : nouveaux) {
                ChatTheme.afficherMessage(zoneChat, m[0], m[1], m[0].equals(pseudo));
            }
            dernierIndex += nouveaux.size();
        } catch (Exception ignore) {}
    }

    private static List<String[]> parser(String json) {
        List<String[]> resultat = new ArrayList<>();
        int i = 0;
        while (i < json.length()) {
            int debut = json.indexOf("{\"auteur\":\"", i);
            if (debut < 0) break;
            debut += 11;
            int fin = trouverFinChaine(json, debut);
            if (fin < 0) break;
            String auteur = desechapper(json.substring(debut, fin));

            int debutMsg = json.indexOf("\"message\":\"", fin);
            if (debutMsg < 0) break;
            debutMsg += 11;
            int finMsg = trouverFinChaine(json, debutMsg);
            if (finMsg < 0) break;
            String message = desechapper(json.substring(debutMsg, finMsg));

            resultat.add(new String[]{auteur, message});
            i = finMsg + 1;
        }
        return resultat;
    }

    private static int trouverFinChaine(String s, int depuis) {
        for (int i = depuis; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\') { i++; continue; }
            if (c == '"') return i;
        }
        return -1;
    }

    private static String echapper(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    private static String desechapper(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char suivant = s.charAt(++i);
                if (suivant == 'n') sb.append('\n');
                else if (suivant == 'r') sb.append('\r');
                else sb.append(suivant);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        String pseudo = ChatTheme.demanderPseudo("REST");

        JFrame fenetre = ChatTheme.creerFenetre("ChapChap REST - " + pseudo);
        ChatTheme.ChatArea zoneChat = ChatTheme.creerZoneChat();
        JTextField champSaisie = ChatTheme.creerChampSaisie();
        JButton boutonEnvoyer = ChatTheme.creerBouton("Envoyer");

        RestChatClient client = new RestChatClient(pseudo, zoneChat);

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
        fenetre.add(ChatTheme.creerEntete("ChapChap REST", "Salon de discussion via HTTP/JSON"), BorderLayout.NORTH);
        fenetre.add(zoneChat, BorderLayout.CENTER);
        fenetre.add(ChatTheme.creerBarreSaisie(champSaisie, boutonEnvoyer), BorderLayout.SOUTH);
        fenetre.setVisible(true);

        ChatTheme.afficherSysteme(zoneChat, pseudo + " a rejoint le salon");

        Timer timer = new Timer(1000, e -> client.rafraichir());
        timer.start();
    }
}
