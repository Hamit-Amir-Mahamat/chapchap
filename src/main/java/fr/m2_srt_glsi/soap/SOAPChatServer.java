package fr.m2_srt_glsi.soap;

import jakarta.xml.ws.Endpoint;

public class SOAPChatServer {

    public static final int PORT = 8083;
    public static final String URL = "http://localhost:" + PORT + "/chat";

    public static void main(String[] args) {
        try {
            Endpoint.publish(URL, new ChatSOAPImpl());
            System.out.println("Serveur SOAP ChapChap demarre");
            System.out.println("Endpoint : " + URL);
            System.out.println("WSDL     : " + URL + "?wsdl");
            System.out.println("En attente de clients...");

            Thread.currentThread().join();
        } catch (Exception e) {
            System.err.println("Erreur serveur SOAP : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
