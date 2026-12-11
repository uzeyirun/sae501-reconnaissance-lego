# Exploration du dataset "Images of LEGO Bricks" (Kaggle)
# On compte le nombre d'images et le nombre de pieces differentes
# pour savoir quelles pieces garder pour le projet.
#
# Lancement : python modele/explorer_dataset.py data

import os
import sys

if len(sys.argv) < 2:
    print("Il faut donner le dossier du dataset, par exemple : python modele/explorer_dataset.py data")
    sys.exit()

dossier = sys.argv[1]
compte = {}   # nom de la piece -> nombre d'images
total = 0

for chemin, sous_dossiers, fichiers in os.walk(dossier):
    for fichier in fichiers:
        if fichier.lower().endswith((".png", ".jpg", ".jpeg")):
            total += 1
            if os.path.basename(chemin) == "dataset":
                # dans le dossier "dataset", toutes les pieces sont melangees :
                # le nom de la piece est dans le nom du fichier
                # exemple : "3003 Brick 2x2 000L.png" -> "3003 Brick 2x2"
                piece = fichier.rsplit(" ", 1)[0]
            else:
                # ailleurs, chaque piece a son propre dossier
                piece = os.path.basename(chemin)
            compte[piece] = compte.get(piece, 0) + 1

print("Nombre d'images :", total)
print("Nombre de pieces :", len(compte))
print()
for piece in sorted(compte):
    print(piece, ":", compte[piece], "images")
