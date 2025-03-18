package fr.iutlens.mmi.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import fr.iutlens.mmi.demo.utils.Music.mute
import fr.iutlens.mmi.demo.ui.theme.MyApplicationTheme
import fr.iutlens.mmi.demo.utils.Music
import fr.iutlens.mmi.demo.utils.loadImage
import fr.iutlens.mmi.demo.utils.loadSound
import fr.iutlens.mmi.demo.utils.loadSpritesheet

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Digital7Font = FontFamily(
    Font(R.font.digital_7, FontWeight.Normal),
    Font(R.font.digital_7,FontWeight.Medium),

)

enum class GameState {
    HOME,
    TUTORIAL,
    PLAYING,
    WON,
    LOSE
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadSpritesheet(R.drawable.decor, 5, 4, 1)
        loadSpritesheet(R.drawable.perso, 3, 1)
        loadSpritesheet(R.drawable.hex, 2, 1)
        loadSpritesheet(R.drawable.duck, 4, 1)

        loadSound(R.raw.message)

        setContent {
            MyApplicationTheme {
                //var game by remember { mutableStateOf(makeGameB()) }
                var gameState by remember { mutableStateOf(GameState.HOME) }
                var gameStarted by remember { mutableStateOf(false) }
                var gameOver by remember { mutableStateOf(false) }
                var timeLeft by remember { mutableStateOf(30) }
                var gameSession by remember { mutableStateOf(0) } // Identifiant unique pour chaque session de jeu
                var showTutorial by remember { mutableStateOf(false) }
                var game by remember { mutableStateOf(makeGameB{
                    gameOver= false
                    gameStarted = false
                }) }

                fun resetGame() {
                    game = makeGameB{
                        gameOver= true
                        gameStarted = false
                    }
                    gameStarted = true
                    gameOver = false
                    timeLeft = 30
                    gameSession++ // Changer la valeur déclenche LaunchedEffect
                }



                fun launchTutorial() {
                    showTutorial = true
                }

                LaunchedEffect(gameSession) { // Se relance à chaque nouvelle partie
                    if (gameStarted) {
                        while (timeLeft > 0) {
                            delay(1000L)
                            timeLeft--
                        }
                        gameOver = true
                    }
                }

                Box(Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.ferme),
                        contentDescription = "Background Image",
                        modifier = Modifier.fillMaxSize()
                    )

                    if (gameOver) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.over),
                                contentDescription = "Game Over",

                            )
                            Button(
                                modifier = Modifier.padding(16.dp),
                                onClick = { resetGame() }
                            ) {
                                Text(text = "Restart", color = Color.White)
                            }
                        }
                    } else if (gameStarted) {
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

                        Joystick(
                            modifier = Modifier
                                .size(100.dp)
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) { game.joystickPosition = it }

                        Button(
                            modifier = Modifier.align(Alignment.TopStart),
                            onClick = { gameStarted = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.home),
                                contentDescription = "Retour à l'accueil",
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                            )
                        }

                        Button(
                            modifier = Modifier.align(Alignment.BottomEnd),
                            onClick = { game.onAction?.invoke(game) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.put),
                                contentDescription = "Posage de Bloc",
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                            )
                        }

                        Text(
                            "Temps restant: $timeLeft sec",
                            color= Color(0xFF915233),
                            style = TextStyle( fontSize = 24.sp, fontFamily = Digital7Font, fontWeight = FontWeight.Normal // Changez selon le style voulu
                            ),
                            modifier = Modifier.align(Alignment.TopCenter)
                        )

                            Image(
                                painter = painterResource(id = R.drawable.full),
                                contentDescription = "Vie restante",
                                modifier = Modifier.size(40.dp).align(Alignment.TopCenter).padding(top = 15.dp, start = 20.dp)
                            )

                            Image(
                                painter = painterResource(id = R.drawable.broken),
                                contentDescription = "Vie perdue",
                                modifier = Modifier.size(40.dp).align(Alignment.TopCenter).padding(top = 15.dp, end = 20.dp)
                            )

                    } else if (showTutorial) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.duck_icon), // Replace with your tutorial image resource
                                contentDescription = "Tutorial Image",
                                modifier = Modifier.fillMaxSize()
                            )
                            Button(
                                onClick = { showTutorial = false }, // Hide the tutorial image
                                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
                            ) {
                                Text(text = "Close", color = Color.White)
                            }
                        }
                    }
                    else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Button(
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                    onClick = { resetGame() }
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.play), // Replace with your tutorial image resource
                                        contentDescription = "Commencer",

                                    )
                                }
                                Button(
                                    modifier = Modifier.padding(16.dp),
                                    onClick = { launchTutorial() }
                                ) {
                                    Text(text = "Tutoriel", color = Color.White)
                                }
                            }
                        }
                        }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopEnd),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            onClick = { mute = !mute }
                        ) {
                            Image(
                                painter = painterResource(id = if (!mute) R.drawable.volumeon else R.drawable.volumeoff),
                                contentDescription = "Toggle Sound",
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                            )
                        }
                    }
                }

                Music(id = R.raw.musiquejeu)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        mute = true
    }
}