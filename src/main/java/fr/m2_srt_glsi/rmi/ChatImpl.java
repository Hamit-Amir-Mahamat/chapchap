package fr.m2_srt_glsi.rmi;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatImpl extends UnicastRemoteObject implements ChatRemote {

    private final List<String> messages = Collections.synchronizedList(new ArrayList<>());

    public ChatImpl() throws RemoteException {
        super();
    }

    @Override
    public void envoyer(String auteur, String message) throws RemoteException {
        String ligne = auteur + "::" + message;
        messages.add(ligne);
        System.out.println("[RMI] " + auteur + " -> " + message);
    }

    @Override
    public List<String> recupererDepuis(int index) throws RemoteException {
        synchronized (messages) {
            if (index < 0 || index >= messages.size()) {
                return new ArrayList<>();
            }
            return new ArrayList<>(messages.subList(index, messages.size()));
        }
    }

    @Override
    public int taille() throws RemoteException {
        return messages.size();
    }
}
