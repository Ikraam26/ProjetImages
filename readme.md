# Métadonnées de fichiers images et stéganographie

Projet POO & Java - L2 - 2026-2027

| | |
|---|---|
| Membres | [NOM1 Prénom1] - [NOM2 Prénom2] |
| Groupe de TD | [groupe] |
| Équipe projet | n° [numéro] |

## Contenu

| Élément | Emplacement |
|---|---|
| Sources Java | `src/` (packages `cli`, `gui`, `modele`, `exploration`, `steganographie`, `exception`) |
| Programmes | `cli.jar` (mode console) et `gui.jar` (interface graphique) |
| Bibliothèques | `lib/` (metadata-extractor 2.19.0, xmpcore 6.1.11) : à garder à côté des jars |
| Javadoc | `javadoc/index.html` |
| Images de test | `exemples/` |
| Rapport et diaporama | `livrables/` |

## Exécution

Java 17 ou plus récent (compatible Java SE 25).

```
java -jar cli.jar
java -jar cli.jar -h            (ou --help)
java -jar cli.jar -d .
java -jar cli.jar -f exemples/vacances/montagne.jpg
java -jar cli.jar -f exemples/logos/logo.png -s "texte ASCII a dissimuler"
java -jar cli.jar -f exemples/logos/logo.png -e
java -jar gui.jar
```

Recompiler les jars (Windows PowerShell) : `.\build.ps1 -Jdk "C:\chemin\vers\jdk"`

## Informations utiles

- **Filtre** : un fichier est retenu si son extension est `.png`, `.jpg` ou `.jpeg` **et** si sa signature
  (premiers octets) est celle d'un PNG (`89 50 4E 47 0D 0A 1A 0A`) ou d'un JPEG (`FF D8 FF`).
- **Stéganographie** : uniquement sur les PNG RGBA (type de couleur 6). Chaque caractère ASCII occupe un pixel :
  ses 8 bits sont répartis par paquets de 2 dans les 2 bits de poids faible de A, R, G et B.
  Le texte est encadré par le tag de début `DEBUT` et le tag de fin `FIN`, écrits à partir du premier pixel,
  ligne par ligne. Capacité : largeur × hauteur − 8 caractères. Un texte vide, accentué, trop long ou contenant
  `FIN` est refusé.
- **Historique** : la liste des images contenant un texte caché est sauvegardée dans
  `ProjetImages_historique.txt`, dans le dossier personnel de l'utilisateur. Ce fichier est commun au mode console
  et au mode graphique.
- **Extension** : aperçu des images dans l'interface graphique (damier pour visualiser la transparence).
