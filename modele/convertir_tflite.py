# Conversion du modele Keras en TensorFlow Lite pour l'application Android
#
# Lancement : python modele/convertir_tflite.py modele/modele_lego.keras modele

import os
import sys

import numpy as np
import tensorflow as tf

if len(sys.argv) < 3:
    print("Utilisation : python modele/convertir_tflite.py <modele.keras> <dossier de sortie>")
    sys.exit()

chemin_keras = sys.argv[1]
sortie = sys.argv[2]

# ordre des classes : celui d'image_dataset_from_directory (ordre alphabetique des dossiers).
# L'application doit utiliser EXACTEMENT cet ordre, sinon les noms seront decales.
PIECES = [
    "2357 brick corner 1x2x2",
    "3001 brick 2x4",
    "3003 brick 2x2",
    "3004 brick 1x2",
    "3005 brick 1x1",
    "3020 plate 2x4",
    "3022 Plate 2x2",
    "3023 Plate 1x2",
    "3024 plate 1x1",
    "3039 roof tile 2x2",
    "3040 roof tile 1x2",
    "3062 Round Brick 1x1",
    "3068 flat tile 2x2",
    "3069 Flat Tile 1x2",
    "3070 Flat Tile 1x1",
]

# 1. conversion
modele = tf.keras.models.load_model(chemin_keras)
convertisseur = tf.lite.TFLiteConverter.from_keras_model(modele)
contenu = convertisseur.convert()

chemin_tflite = os.path.join(sortie, "modele_lego.tflite")
with open(chemin_tflite, "wb") as f:
    f.write(contenu)
print("Modele ecrit :", chemin_tflite, "-", round(len(contenu) / 1e6, 1), "Mo")

# 2. fichier des noms de pieces (une ligne par classe, dans l'ordre du modele)
chemin_labels = os.path.join(sortie, "labels.txt")
with open(chemin_labels, "w", encoding="utf-8") as f:
    f.write("\n".join(PIECES) + "\n")
print("Noms ecrits :", chemin_labels)

# 3. verification : Keras et TFLite doivent donner les memes resultats
interprete = tf.lite.Interpreter(model_path=chemin_tflite)
interprete.allocate_tensors()
entree = interprete.get_input_details()[0]
sortie_tflite = interprete.get_output_details()[0]
print("Entree TFLite :", entree["shape"], entree["dtype"].__name__)
print("Sortie TFLite :", sortie_tflite["shape"], sortie_tflite["dtype"].__name__)

rng = np.random.default_rng(0)
ecart_max = 0.0
memes_classes = 0
essais = 20
for _ in range(essais):
    # image au hasard, pixels de 0 a 255 (comme dans l'entrainement)
    image = rng.integers(0, 256, size=(1, 224, 224, 3)).astype("float32")
    p_keras = modele.predict(image, verbose=0)[0]
    interprete.set_tensor(entree["index"], image)
    interprete.invoke()
    p_tflite = interprete.get_tensor(sortie_tflite["index"])[0]
    ecart_max = max(ecart_max, float(np.abs(p_keras - p_tflite).max()))
    memes_classes += int(p_keras.argmax() == p_tflite.argmax())

print(f"Ecart maximum entre Keras et TFLite : {ecart_max:.2e}")
print(f"Meme classe predite : {memes_classes}/{essais}")
