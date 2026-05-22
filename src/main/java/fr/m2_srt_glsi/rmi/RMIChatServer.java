package fr.m2_srt_glsi.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMIChatServer {

    public static final int PORT = 1099;
    public static final String NOM_SERVICE = "ChapChapRMI";

    public static void main(String[] args) {
        try {
            ChatImpl service = new ChatImpl();
            Registry registry = LocateRegistry.createRegistry(PORT);
            registry.rebind(NOM_SERVICE, service);

            System.out.println("Serveur RMI ChapChap demarre");
            System.out.println("Port    : " + PORT);
            System.out.println("Service : " + NOM_SERVICE);
            System.out.println("En attente de clients...");

            Thread.currentThread().join();
        } catch (Exception e) {
            System.err.println("Erreur serveur RMI : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
