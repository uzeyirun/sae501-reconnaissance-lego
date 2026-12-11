# Reconnaissance de pièces LEGO – Android & TensorFlow Lite

Application mobile **Android (Kotlin, Jetpack Compose)** qui reconnaît une pièce LEGO à partir d'une photo, grâce à un réseau de neurones embarqué directement sur le téléphone (**TensorFlow Lite**).

> Projet réalisé en binôme dans le cadre de la **SAÉ 5.01** du BUT Informatique (3e année, parcours Réalisation d'applications), Université de Lorraine – projet en cours.

## Objectif

Prendre en photo une pièce LEGO (ou importer une image depuis la galerie) et afficher son type avec un pourcentage de confiance. L'application gardera un historique des reconnaissances.

## Le modèle

- **15 pièces** reconnues (briques, plaques, tuiles… voir `modele/ClassesLego.txt`), à partir du dataset « Images of LEGO Bricks » (Kaggle).
- Transfert d'apprentissage avec **MobileNetV2** pré-entraîné (images 224×224).
- Précision sur le jeu de test : **88,3 %**.
- Version **TensorFlow Lite quantifiée** : **2,5 Mo** (contre 9,9 Mo pour le modèle Keras), **88,6 %** de précision mesurée avec l'interpréteur TensorFlow Lite.
- Augmentation de données et fine-tuning testés puis écartés après analyse des matrices de confusion.

Ces scores sont mesurés sur des rendus 3D pris à distance fixe : une baisse est attendue sur de vraies photos.

## Ma contribution

- **Conversion du modèle Keras vers TensorFlow Lite** avec un script Python (`modele/convertir_tflite.py`), avec vérification numérique : écart maximal de 0,000005 sur 20 entrées, même classe prédite 20 fois sur 20.
- **Fichier des 15 classes** et contrôle de leur ordre par rapport à l'entraînement, pour que l'application affiche le bon nom de pièce.
- **Premier écran Android en Kotlin** (`modele/ActiviteDetectionLego.kt`) : choix d'une image dans la galerie avec le sélecteur de photos Android, affichage et redimensionnement de l'image.
- Exploration du dataset, choix des pièces, analyse des résultats et rapports d'avancement hebdomadaires, en binôme.

## Technologies

- **Android** : Kotlin, Jetpack Compose, Android Studio, Gradle (Kotlin DSL)
- **IA** : Python, TensorFlow / Keras, MobileNetV2, TensorFlow Lite (quantification), Google Colab
- **Qualité** : tests unitaires JUnit (couche domaine testée avec un classifieur factice), intégration continue (vérification des scripts Python avec flake8)

## Organisation du dépôt

- `app/`, `gradle/` et fichiers Gradle : projet Android Studio
  - `app/src/main/java/com/example/legoscan/domaine/` : couche métier (`Classifieur`, `AnalyseurPieces`, `Prediction`), indépendante d'Android
  - `app/src/test/` : tests unitaires
- `modele/` : scripts Python, notebooks (entraînement, amélioration, conversion) et modèles entraînés (`.keras`, `.tflite`)
- `data/` : images du dataset, non versionnées (trop lourdes)

## Lancer le projet

**Application** : ouvrir le dossier dans Android Studio, puis lancer sur un émulateur ou un téléphone Android.

**Tests unitaires** :

```
./gradlew test
```

**Modèle** :

1. Télécharger le dataset « Images of LEGO Bricks » sur Kaggle et le dézipper dans `data/`
2. Explorer le dataset : `python modele/explorer_dataset.py data`
3. Convertir le modèle : `python modele/convertir_tflite.py modele/modele_lego.keras modele`

## Avancement

- Fait : modèle entraîné, amélioré et converti en TensorFlow Lite ; écran de sélection d'image ; couche domaine testée.
- À venir : intégration du modèle dans l'application, prise de photo avec la caméra, historique des reconnaissances.
