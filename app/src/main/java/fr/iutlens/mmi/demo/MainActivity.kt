package fr.iutlens.mmi.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import fr.iutlens.mmi.demo.utils.Music.mute
import fr.iutlens.mmi.demo.ui.theme.MyApplicationTheme
import fr.iutlens.mmi.demo.utils.Music
import fr.iutlens.mmi.demo.utils.loadImage
import fr.iutlens.mmi.demo.utils.loadSound
import fr.iutlens.mmi.demo.utils.loadSpritesheet

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadSpritesheet(R.drawable.decor, 5, 4, 1)
        loadSpritesheet(R.drawable.perso, 3, 1)
        loadSpritesheet(R.drawable.hex, 2, 1)
        loadSpritesheet(R.drawable.duck, 3, 1)

        loadSound(R.raw.message)
        val gameB = makeGameB()

        setContent {
            MyApplicationTheme {
                var game by remember { mutableStateOf(gameB) }
                var gameStarted by remember { mutableStateOf(false) }

                Box(Modifier.fillMaxSize()) {
                    // Image de fond dans le jeu
                    Image(
                        painter = painterResource(id = R.drawable.ferme),
                        contentDescription = "Background Image",
                        modifier = Modifier.fillMaxSize()
                    )

                    // Si le jeu a commencé, on affiche le contenu du jeu
                    if (gameStarted) {
                        game.View(modifier = Modifier.fillMaxSize())

                        game.padAction?.let { action ->
                            Pad(
                                Modifier
                                    .size(200.dp)
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                                action = action
                            )
                        }

                        if (game == gameB) {
                            Joystick(
                                modifier = Modifier
                                    .size(200.dp)
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) { game.joystickPosition = it }
                        }

                        // Bouton pour revenir à l'accueil
                        // Bouton pour revenir à l'accueil avec une image
                            Button(
                                modifier = Modifier
                                    .align(Alignment.TopStart),
                                onClick = { gameStarted = false },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.home),
                                    contentDescription = "Retour à l'accueil",
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }


                    } else {
                        // Affichage de l'écran d'accueil avec le bouton "start"
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.5f)), // Fond sombre
                            contentAlignment = Alignment.Center
                        ) {
                            Button(
                                modifier = Modifier.padding(16.dp),
                                onClick = { gameStarted = true }
                            ) {
                                Text(text = "Start", color = Color.White)
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.SpaceBetween) {
                    Spacer(modifier = Modifier.weight(1f))
                    Button(colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent), onClick = { mute = !mute }) {
                        Image(
                            painter = painterResource(id = if (!mute) R.drawable.volumeon else R.drawable.volumeoff),
                            contentDescription = "Toggle Sound",
                            modifier = Modifier.size(50.dp)
                                .clip(RoundedCornerShape(10.dp))// Ajuste la taille selon ton besoin
                        )
                    }
                }


                Music(id = R.raw.jungle2)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        mute = true
    }
}
