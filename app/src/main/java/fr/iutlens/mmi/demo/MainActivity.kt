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
import androidx.compose.ui.platform.LocalContext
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
    Font(R.font.digital_7, FontWeight.Medium)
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

        // Préchargement des ressources
        loadSpritesheet(R.drawable.decor, 5, 4, 1)
        loadSpritesheet(R.drawable.perso, 3, 1)
        loadSpritesheet(R.drawable.hex, 2, 1)
        loadSpritesheet(R.drawable.duck, 4, 1)
        loadSpritesheet(R.drawable.vers, 1, 1)

        loadSound(R.raw.message)

        setContent {
            MyApplicationTheme {
                var gameState by remember { mutableStateOf(GameState.HOME) }
                var timeLeft by remember { mutableStateOf(30) }
                var gameSession by remember { mutableStateOf(0) }

                var game by remember {
                    mutableStateOf(
                        makeGameB { won ->
                            gameState = if (won) GameState.WON else GameState.LOSE
                        }
                    )
                }


                fun resetGame() {
                    game = makeGameB { won ->
                        gameState = if (won) GameState.WON else GameState.LOSE
                    }
                    gameState = GameState.HOME
                    timeLeft = 30
                    gameSession++
                }

                fun launchTutorial() {
                    gameState = GameState.TUTORIAL
                }

                LaunchedEffect(gameSession) {
                    if (gameState == GameState.PLAYING) {
                        while (timeLeft > 0) {
                            delay(1000L)
                            timeLeft--
                        }
                        gameState = GameState.LOSE
                    }
                }

                Box(Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.ferme),
                        contentDescription = "Background Image",
                        modifier = Modifier.fillMaxSize()
                    )

                    when (gameState) {
                        GameState.HOME -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Button(
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                        onClick = {
                                            resetGame()
                                            gameState = GameState.PLAYING
                                        }
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.play),
                                            contentDescription = "Commencer"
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

                        GameState.TUTORIAL -> {
                            Box(
                                modifier = Modifier.fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.8f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.duck_icon),
                                    contentDescription = "Tutorial Image",
                                    modifier = Modifier.fillMaxSize()
                                )
                                Button(
                                    onClick = { gameState = GameState.HOME },
                                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
                                ) {
                                    Text(text = "Fermer", color = Color.White)
                                }
                            }
                        }

                        GameState.PLAYING -> {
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
                                    .size(150.dp)
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) { game.joystickPosition = it }

                            Button(
                                modifier = Modifier.align(Alignment.TopStart),
                                onClick = { gameState = GameState.HOME },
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
                                color = Color(0xFF915233),
                                style = TextStyle(
                                    fontSize = 24.sp,
                                    fontFamily = Digital7Font,
                                    fontWeight = FontWeight.Normal
                                ),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 10.dp)
                            )

                            // Vies affichées à gauche et à droite
                            Image(
                                painter = painterResource(id = R.drawable.full),
                                contentDescription = "Vie restante",
                                modifier = Modifier
                                    .size(40.dp)
                                    .align(Alignment.TopStart)
                                    .padding(15.dp)
                            )

                            Image(
                                painter = painterResource(id = R.drawable.broken),
                                contentDescription = "Vie perdue",
                                modifier = Modifier
                                    .size(40.dp)
                                    .align(Alignment.TopEnd)
                                    .padding(15.dp)
                            )
                        }

                        GameState.LOSE -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.over),
                                    contentDescription = "Game Over"
                                )
                                Button(
                                    modifier = Modifier.padding(16.dp),
                                    onClick = { resetGame()
                                        gameState = GameState.PLAYING
                                    }
                                ) {
                                    Text(text = "Recommencer", color = Color.White)
                                }
                            }
                        }

                        GameState.WON -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.gagne),
                                    contentDescription = "Game Over"
                                )
                                Button(
                                    modifier = Modifier.padding(16.dp),
                                    onClick = { resetGame()
                                        gameState = GameState.PLAYING
                                    }
                                ) {
                                    Text(text = "Recommencer", color = Color.White)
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
