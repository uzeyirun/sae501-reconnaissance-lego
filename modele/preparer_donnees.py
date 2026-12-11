# Preparation des donnees pour l'entrainement du modele
# On garde seulement les pieces choisies, et on separe leurs images en 3 groupes :
#   - train      (70 %) : images utilisees pour apprendre
#   - validation (15 %) : images pour verifier le modele pendant l'entrainement
#   - test       (15 %) : images gardees de cote pour la note finale du modele
#
# Lancement : python modele/preparer_donnees.py data/dataset data/prepare

import os
import random
import shutil
import sys

# pieces gardees pour le projet (noms exacts affiches par explorer_dataset.py)
# meme taille de base (1x1, 1x2, 2x2, 2x4) dans plusieurs familles :
# le modele doit apprendre la hauteur et les tenons, pas seulement la forme
PIECES = [
    # briques
    "3005 brick 1x1",
    "3004 brick 1x2",
    "3003 brick 2x2",
    "3001 brick 2x4",
    "3062 Round Brick 1x1",
    # plaques
    "3024 plate 1x1",
    "3023 Plate 1x2",
    "3022 Plate 2x2",
    "3020 plate 2x4",
    # tuiles lisses
    "3070 Flat Tile 1x1",
    "3069 Flat Tile 1x2",
    "3068 flat tile 2x2",
    # pieces inclinees et d'angle
    "3040 roof tile 1x2",
    "3039 roof tile 2x2",
    "2357 brick corner 1x2x2",
]

if len(sys.argv) < 3:
    print("Utilisation : python modele/preparer_donnees.py <dossier dataset> <dossier de sortie>")
    sys.exit()

source = sys.argv[1]
sortie = sys.argv[2]

if not PIECES:
    print("La liste PIECES est vide : il faut d'abord choisir les pieces.")
    sys.exit()

# 1. on regroupe les images par piece, puis par position
# Chaque position de la piece est photographiee 2 fois (camera gauche L et camera droite R).
# Les 2 images se ressemblent presque, donc elles doivent aller dans le meme groupe :
# sinon le modele serait teste sur une image qu'il a quasiment deja vue.
images = {}   # piece -> { position -> [fichiers] }
for fichier in os.listdir(source):
    if not fichier.lower().endswith(".png"):
        continue
    nom = os.path.splitext(fichier)[0]       # "3003 Brick 2x2 000L"
    piece, numero = nom.rsplit(" ", 1)       # "3003 Brick 2x2" et "000L"
    if piece not in PIECES:
        continue
    position = numero.rstrip("LR")           # "000"
    images.setdefault(piece, {}).setdefault(position, []).append(fichier)

# 2. pour chaque piece, on melange les positions et on les repartit
random.seed(42)   # pour obtenir la meme repartition a chaque lancement
for piece in PIECES:
    if piece not in images:
        print("Piece introuvable :", piece)
        continue

    positions = sorted(images[piece])
    random.shuffle(positions)
    n = len(positions)
    fin_train = int(n * 0.70)
    fin_val = int(n * 0.85)
    groupes = {
        "train": positions[:fin_train],
        "validation": positions[fin_train:fin_val],
        "test": positions[fin_val:],
    }

    for groupe, liste in groupes.items():
        dossier = os.path.join(sortie, groupe, piece)
        os.makedirs(dossier, exist_ok=True)
        for position in liste:
            for fichier in images[piece][position]:
                shutil.copy(os.path.join(source, fichier), dossier)

    print(piece, ":", len(groupes["train"]) * 2, "train /",
          len(groupes["validation"]) * 2, "validation /",
          len(groupes["test"]) * 2, "test")

print("Donnees pretes dans", sortie)
