// Projet Android Studio nomme "LegoReco" -> package com.example.legoreco.
// Si le projet a un autre nom, remplacer la ligne "package" par celle du MainActivity.kt genere.
package com.example.legoreco

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    EcranAccueil()
                }
            }
        }
    }
}

// Premier ecran : un bouton pour choisir une image dans la galerie, puis on l'affiche.
@Composable
fun EcranAccueil() {
    val context = LocalContext.current

    // l'image choisie (null tant que l'utilisateur n'a rien choisi)
    var image by remember { mutableStateOf<Bitmap?>(null) }
    var erreur by remember { mutableStateOf(false) }

    // selecteur de photos d'Android : pas besoin de demander de permission
    val galerie = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        // uri vaut null si l'utilisateur ferme la galerie sans rien choisir
        if (uri != null) {
            val bitmap = chargerImage(context, uri)
            image = bitmap
            erreur = bitmap == null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Reconnaissance de pièces LEGO",
            style = MaterialTheme.typography.headlineSmall
        )

        // zone d'affichage de l'image (prend toute la place disponible)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val bitmap = image
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Image choisie",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(if (erreur) "Impossible de lire cette image." else "Aucune image choisie")
            }
        }

        Button(onClick = {
            galerie.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }) {
            Text("Choisir une image")
        }

        // Semaine prochaine : un bouton "Reconnaitre" qui enverra `image` au modele TFLite.
    }
}

// Taille maximale (en pixels) du grand cote de l'image gardee en memoire.
// Une photo de telephone peut depasser 50 millions de pixels : trop lourd pour la memoire
// et pour l'affichage (l'app planterait). Le modele n'a besoin que de 224 x 224,
// donc 1024 suffit largement.
private const val TAILLE_MAX = 1024

// Facteur de reduction (1, 2, 4, 8...) pour que le grand cote reste proche de TAILLE_MAX.
private fun calculerEchelle(largeur: Int, hauteur: Int): Int {
    var echelle = 1
    while (maxOf(largeur, hauteur) / (echelle * 2) >= TAILLE_MAX) {
        echelle *= 2
    }
    return echelle
}

// Transforme l'image choisie (un "uri") en Bitmap reduit.
// Renvoie null si la lecture echoue.
fun chargerImage(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // ImageDecoder gere aussi la rotation des photos prises en portrait.
            // ALLOCATOR_SOFTWARE : on pourra lire les pixels (utile pour le modele).
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.setTargetSampleSize(calculerEchelle(info.size.width, info.size.height))
            }
        } else {
            // anciens Android : on lit d'abord la taille de l'image, puis on la charge reduite
            val bornes = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { flux ->
                BitmapFactory.decodeStream(flux, null, bornes)
            }
            val options = BitmapFactory.Options().apply {
                inSampleSize = calculerEchelle(bornes.outWidth, bornes.outHeight)
            }
            context.contentResolver.openInputStream(uri)?.use { flux ->
                BitmapFactory.decodeStream(flux, null, options)
            }
        }
    } catch (e: Exception) {
        null
    }
}
