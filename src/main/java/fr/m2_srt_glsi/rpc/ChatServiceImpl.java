package fr.m2_srt_glsi.rpc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatServiceImpl {

    private static final List<String> messages = Collections.synchronizedList(new ArrayList<>());

    public boolean envoyer(String auteur, String message) {
        messages.add(auteur + "::" + message);
        System.out.println("[RPC] " + auteur + " -> " + message);
        return true;
    }

    public Object[] recupererDepuis(int index) {
        synchronized (messages) {
            if (index < 0 || index >= messages.size()) return new Object[0];
            return messages.subList(index, messages.size()).toArray();
        }
    }

    public int taille() {
        return messages.size();
    }
}
