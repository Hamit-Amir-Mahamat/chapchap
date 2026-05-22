# ChapChap

Salon de discussion multi-architectures implémenté en Java avec quatre services web :
RMI, REST, SOAP (JAX-WS) et XML-RPC. Chaque architecture est isolée dans son
propre package et expose la même fonctionnalité (envoyer un message, récupérer
les messages depuis un index donné).

Projet réalisé par le groupe **M2 SRT & GLSI** :
Membre 1 : Mamadou Abdoul Hamid Diallo  M2GLSI
Membre 2 : Aminata BA   M2GLSI
Membre 3 : Die SYLLA  M2GLSI
Membre 4 : Hamit Amir MAHAMAT M2 SRT


## Prérequis

- JDK 17 ou supérieur
- Maven 3.6 ou supérieur

## Compilation

Une seule fois, à l'ouverture du projet :

```
mvn clean compile
```

## Lancement

**Important** : il faut toujours lancer le **serveur** en premier (dans un terminal)
et **laisser ce terminal ouvert**, puis lancer le **client** dans un second terminal.
Pour tester le multi-utilisateurs, ouvrir plusieurs clients en parallèle.

### Syntaxe PowerShell (Windows)

PowerShell interprète le `.` dans `-Dexec.mainClass` comme un accès à une propriété.
Il faut donc **entourer le paramètre `-D` de guillemets** :

```powershell
mvn exec:java "-Dexec.mainClass=fr.m2_srt_glsi.rmi.RMIChatServer"
```

### Syntaxe bash / cmd

Sur macOS, Linux ou `cmd.exe` Windows, les guillemets ne sont pas nécessaires :

```bash
mvn exec:java -Dexec.mainClass=fr.m2_srt_glsi.rmi.RMIChatServer
```

### RMI (port 1099)

```powershell
mvn exec:java "-Dexec.mainClass=fr.m2_srt_glsi.rmi.RMIChatServer"
mvn exec:java "-Dexec.mainClass=fr.m2_srt_glsi.rmi.RMIChatClient"
```

### REST (port 8082)

```powershell
mvn exec:java "-Dexec.mainClass=fr.m2_srt_glsi.rest.RestChatServer"
mvn exec:java "-Dexec.mainClass=fr.m2_srt_glsi.rest.RestChatClient"
```

L'API REST est consultable directement dans un navigateur :
`http://localhost:8082/api/messages?from=0`

### SOAP (port 8083)

```powershell
mvn exec:java "-Dexec.mainClass=fr.m2_srt_glsi.soap.SOAPChatServer"
mvn exec:java "-Dexec.mainClass=fr.m2_srt_glsi.soap.SOAPChatClient"
```

Le WSDL est consultable sur `http://localhost:8083/chat?wsdl`.

### XML-RPC (port 8084)

```powershell
mvn exec:java "-Dexec.mainClass=fr.m2_srt_glsi.rpc.RPCChatServer"
mvn exec:java "-Dexec.mainClass=fr.m2_srt_glsi.rpc.RPCChatClient"
```

## Structure du projet

```
chapchap/
├── pom.xml
└── src/main/java/fr/m2_srt_glsi/
    ├── ui/         ChatTheme.java
    ├── rmi/        ChatRemote, ChatImpl, RMIChatServer, RMIChatClient
    ├── rest/       RestChatServer, RestChatClient
    ├── soap/       ChatSOAPService, ChatSOAPImpl, SOAPChatServer, SOAPChatClient
    └── rpc/        ChatServiceImpl, RPCChatServer, RPCChatClient
```

Le module `ui` est partagé entre les quatre clients afin que l'interface
graphique soit identique quel que soit le protocole utilisé.

## Test multi-utilisateurs

Pour vérifier le fonctionnement multi-clients :

1. Lancer le serveur dans un premier terminal — **laisser ce terminal ouvert**.
2. Lancer un premier client dans un deuxième terminal, choisir un pseudo (ex. Alice).
3. Lancer un second client dans un troisième terminal, choisir un autre pseudo (ex. Bob).

Les messages envoyés par un client apparaissent chez les autres après une seconde
maximum (polling toutes les secondes).

## Arrêter un serveur

Faire `Ctrl+C` dans le terminal du serveur.
