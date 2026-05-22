package fr.m2_srt_glsi.soap;

import jakarta.jws.WebService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@WebService(
        endpointInterface = "fr.m2_srt_glsi.soap.ChatSOAPService",
        serviceName = "ChatService",
        portName = "ChatPort",
        targetNamespace = "http://chapchap.m2srtglsi.fr/"
)
public class ChatSOAPImpl implements ChatSOAPService {

    private final List<String> messages = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void envoyer(String auteur, String message) {
        messages.add(auteur + "::" + message);
        System.out.println("[SOAP] " + auteur + " -> " + message);
    }

    @Override
    public String[] recupererDepuis(int index) {
        synchronized (messages) {
            if (index < 0 || index >= messages.size()) return new String[0];
            return messages.subList(index, messages.size()).toArray(new String[0]);
        }
    }

    @Override
    public int taille() {
        return messages.size();
    }
}
