package fr.m2_srt_glsi.rest;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RestChatServer {

    public static final int PORT = 8082;

    private static final List<String[]> messages = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws Exception {
        HttpServer serveur = HttpServer.create(new InetSocketAddress(PORT), 0);

        serveur.createContext("/api/messages", RestChatServer::traiterMessages);
        serveur.createContext("/api/count", RestChatServer::traiterCompte);

        serveur.setExecutor(null);
        serveur.start();

        System.out.println("Serveur REST ChapChap demarre");
        System.out.println("URL  : http://localhost:" + PORT + "/api/messages");
        System.out.println("Test : http://localhost:" + PORT + "/api/messages?from=0");
        System.out.println("En attente de clients...");

        Thread.currentThread().join();
    }

    private static void traiterMessages(HttpExchange echange) throws IOException {
        String methode = echange.getRequestMethod();

        if ("POST".equalsIgnoreCase(methode)) {
            String corps = new String(echange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String auteur = extraireChamp(corps, "auteur");
            String message = extraireChamp(corps, "message");
            if (auteur != null && message != null) {
                messages.add(new String[]{auteur, message});
                System.out.println("[REST] " + auteur + " -> " + message);
                envoyer(echange, 200, "{\"statut\":\"ok\"}");
            } else {
                envoyer(echange, 400, "{\"erreur\":\"champs manquants\"}");
            }
            return;
        }

        if ("GET".equalsIgnoreCase(methode)) {
            String requete = echange.getRequestURI().getQuery();
            int depuis = 0;
            if (requete != null && requete.startsWith("from=")) {
                try { depuis = Integer.parseInt(requete.substring(5)); } catch (NumberFormatException ignore) {}
            }
            envoyer(echange, 200, serialiserMessages(depuis));
            return;
        }

        envoyer(echange, 405, "{\"erreur\":\"methode non autorisee\"}");
    }

    private static void traiterCompte(HttpExchange echange) throws IOException {
        envoyer(echange, 200, "{\"count\":" + messages.size() + "}");
    }

    private static String serialiserMessages(int depuis) {
        StringBuilder sb = new StringBuilder("[");
        synchronized (messages) {
            for (int i = depuis; i < messages.size(); i++) {
                if (i > depuis) sb.append(",");
                String[] m = messages.get(i);
                sb.append("{\"auteur\":\"").append(echapper(m[0]))
                  .append("\",\"message\":\"").append(echapper(m[1])).append("\"}");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private static String extraireChamp(String json, String champ) {
        String motif = "\"" + champ + "\":\"";
        int debut = json.indexOf(motif);
        if (debut < 0) return null;
        debut += motif.length();
        StringBuilder sb = new StringBuilder();
        for (int i = debut; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                char suivant = json.charAt(++i);
                if (suivant == 'n') sb.append('\n');
                else if (suivant == 'r') sb.append('\r');
                else if (suivant == 't') sb.append('\t');
                else sb.append(suivant);
            } else if (c == '"') {
                return sb.toString();
            } else {
                sb.append(c);
            }
        }
        return null;
    }

    private static String echapper(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private static void envoyer(HttpExchange echange, int code, String corps) throws IOException {
        byte[] octets = corps.getBytes(StandardCharsets.UTF_8);
        echange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        echange.sendResponseHeaders(code, octets.length);
        try (OutputStream os = echange.getResponseBody()) {
            os.write(octets);
        }
    }
}
