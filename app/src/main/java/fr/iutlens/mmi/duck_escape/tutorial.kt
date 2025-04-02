@file:OptIn(ExperimentalMaterial3Api::class)
package fr.iutlens.mmi.duck_escape
import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.iutlens.mmi.duck_escape.utils.loadImage

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun TutoPage(onBack: () -> Unit = {}) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tutoriel") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Section Objectif
            TutorialSection(
                title = "Objectif du jeu",
                content = "Dans Duck Escape, votre mission est d'enfermer un canard en plaçant des blocs avant qu'il ne s'échappe de la carte. Le canard, lui, tente de rejoindre l'une des cases situées sur le bord de l'hexagone. Si vous l'empêchez de sortir, vous gagnez la partie !",
                color = Color(0xFFE3F2FD)
            )

            // Section Règles
            TutorialSection(
                title = "Règles du jeu",
                content = "• Carte hexagonale : Le jeu se déroule sur une grille hexagonale.\n\n" +
                        "• Déplacements du canard : Après chaque pose de bloc, le canard avance automatiquement en choisissant toujours le chemin le plus court vers la sortie.\n\n" +
                        "• Déplacements du joueur : Vous contrôlez un personnage qui peut se déplacer sur les cases libres et poser des blocs.\n\n" +
                        "• Pose des blocs : Vous pouvez poser un bloc sur n'importe quelle case libre sauf sur une case déjà occupée ou sur la case du canard.\n\n" +
                        "• Décompte du temps : Une partie dure 45 secondes. Si le temps atteint 0, le canard gagne automatiquement.\n\n" +
                        "• Défaite immédiate : Si le canard atteint une case en bord de map, la partie est perdue.",
                color = Color(0xFFE1F5FE)
            )

            // Section Déroulement avec images pour les bonus
            TutorialSection(
                title = "Déroulement d'une partie",
                content = "1. Début du jeu : 20 blocs sont placés aléatoirement sur la carte.\n\n" +
                        "2. Placement des blocs : Le joueur pose des blocs pour enfermer le canard.\n\n" +
                        "3. Mouvements du canard : À chaque bloc placé, le canard avance vers la sortie.\n\n" +
                        " Utilisation des bonus :\n" +
                        "   • Tas de bois : Ajoute instantanément 3 blocs aléatoires.\n" +
                        "   • Corde : Permet de poser des blocs pendant 3 secondes sans que le canard ne bouge.\n\n" +
                        "5. Victoire ou défaite : Enfermez le canard pour gagner !",
                color = Color(0xFFE0F7FA),
                bonusImages = true  // Activer l'affichage des images
            )

            // Section Conseils
            TutorialSection(
                title = "Conseils et stratégies",
                content = "• Anticipez les mouvements du canard : Placez vos blocs de manière stratégique.\n\n" +
                        "• Utilisez les bonus intelligemment : Le tas de bois peut bloquer une issue inattendue.\n\n" +
                        "• Ne vous enfermez pas vous-même : Gardez toujours un chemin libre pour votre personnage.",
                color = Color(0xFFE0F2F1)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Bonne chance et amusez-vous bien sur Duck Escape ! 🦆🎮",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

        }
    }
}

@Composable
fun TutorialSection(
    title: String,
    content: String,
    color: Color,
    bonusImages: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Premier paragraphe de contenu (avant les bonus)
            val contentParts = content.split("Utilisation des bonus :")
            if (contentParts.isNotEmpty()) {
                Text(
                    text = contentParts[0],
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }

            // Section des bonus avec images
            if (bonusImages && contentParts.size > 1) {
                Text(
                    text = "4. Utilisation des bonus :",
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                // Bonus du tas de bois avec image
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bois),
                        contentDescription = "Tas de bois",
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tas de bois : Ajoute instantanément 3 blocs aléatoires.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }

                // Bonus de la corde avec image
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.corde),
                        contentDescription = "Corde",
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Corde : Permet de poser des blocs pendant 3 secondes sans que le canard ne bouge.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }

                // Paragraphe final (après les bonus)
                val finalParts = contentParts[1].split("5. Victoire ou défaite")
                if (finalParts.size > 1) {
                    Text(
                        text = "5. Victoire ou défaite" + finalParts[1],
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            } else {
                // Si pas d'images de bonus, afficher le texte complet
                Text(
                    text = content,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}