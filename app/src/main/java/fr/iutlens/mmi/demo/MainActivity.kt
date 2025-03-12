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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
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

        setContent {
            MyApplicationTheme {
                var game by remember { mutableStateOf(makeGameB()) }
                var gameStarted by remember { mutableStateOf(false) }
                var gameOver by remember { mutableStateOf(false) }
                var timeLeft by remember { mutableStateOf(30) }

                fun resetGame() {
                    game = makeGameB()
                    gameStarted = true
                    gameOver = false
                    timeLeft = 30
                }

                LaunchedEffect(gameStarted) {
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
                            Text("Game Over", color = Color.Red)
                            Button(onClick = { resetGame() }) {
                                Text(text = "Restart")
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
                            onClick = {
                                game.onAction?.let { it(game) }
                                      },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.put),
                                contentDescription = "Retour à l'accueil",
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                            )
                        }



                        Text("Time left: $timeLeft sec", color = Color.White, modifier = Modifier.align(Alignment.TopCenter))
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Button(
                                modifier = Modifier.padding(16.dp),
                                onClick = { resetGame() }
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
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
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
