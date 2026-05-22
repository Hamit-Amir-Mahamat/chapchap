package fr.m2_srt_glsi.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;

@WebService(name = "Chat", targetNamespace = "http://chapchap.m2srtglsi.fr/")
@SOAPBinding(style = SOAPBinding.Style.RPC)
public interface ChatSOAPService {

    @WebMethod
    void envoyer(@WebParam(name = "auteur") String auteur,
                 @WebParam(name = "message") String message);

    @WebMethod
    String[] recupererDepuis(@WebParam(name = "index") int index);

    @WebMethod
    int taille();
}
