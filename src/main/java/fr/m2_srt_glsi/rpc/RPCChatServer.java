package fr.m2_srt_glsi.rpc;

import org.apache.xmlrpc.server.PropertyHandlerMapping;
import org.apache.xmlrpc.server.XmlRpcServerConfigImpl;
import org.apache.xmlrpc.webserver.WebServer;

public class RPCChatServer {

    public static final int PORT = 8084;
    public static final String NOM_HANDLER = "Chat";

    public static void main(String[] args) {
        try {
            WebServer serveur = new WebServer(PORT);
            PropertyHandlerMapping mapping = new PropertyHandlerMapping();
            mapping.addHandler(NOM_HANDLER, ChatServiceImpl.class);

            XmlRpcServerConfigImpl config = (XmlRpcServerConfigImpl) serveur.getXmlRpcServer().getConfig();
            config.setEnabledForExtensions(true);
            config.setContentLengthOptional(false);

            serveur.getXmlRpcServer().setHandlerMapping(mapping);
            serveur.start();

            System.out.println("Serveur XML-RPC ChapChap demarre");
            System.out.println("URL     : http://localhost:" + PORT + "/");
            System.out.println("Handler : " + NOM_HANDLER);
            System.out.println("En attente de clients...");

            Thread.currentThread().join();
        } catch (Exception e) {
            System.err.println("Erreur serveur XML-RPC : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
