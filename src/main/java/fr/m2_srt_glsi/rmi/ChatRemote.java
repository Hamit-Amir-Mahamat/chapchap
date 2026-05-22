package fr.m2_srt_glsi.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ChatRemote extends Remote {

    void envoyer(String auteur, String message) throws RemoteException;

    List<String> recupererDepuis(int index) throws RemoteException;

    int taille() throws RemoteException;
}
