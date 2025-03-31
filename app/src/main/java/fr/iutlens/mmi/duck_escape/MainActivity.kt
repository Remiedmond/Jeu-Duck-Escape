package fr.iutlens.mmi.duck_escape

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import fr.iutlens.mmi.duck_escape.utils.Music
import fr.iutlens.mmi.duck_escape.utils.Music.mute
import fr.iutlens.mmi.duck_escape.ui.theme.MyApplicationTheme
import fr.iutlens.mmi.duck_escape.utils.loadSound
import fr.iutlens.mmi.duck_escape.utils.loadSpritesheet
import androidx.compose.animation.core.*
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.input.key.Key.Companion.Music
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest

val Digital7Font = FontFamily(
    Font(R.font.digital_7, FontWeight.Normal),
    Font(R.font.digital_7, FontWeight.Medium)
)

enum class GameState {
    HOME,
    TUTORIAL,
    PLAYING,
    WON,
    LOSE,
    CREDITS
}

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Préchargement des ressources
        loadSpritesheet(R.drawable.decor, 5, 4, 1)
        loadSpritesheet(R.drawable.perso, 3, 1)
        loadSpritesheet(R.drawable.hex, 2, 1)
        loadSpritesheet(R.drawable.bois, 1, 1)
        loadSpritesheet(R.drawable.duck, 4, 1)
        loadSpritesheet(R.drawable.corde, 1, 1)

        loadSound(R.raw.message)

        setContent {
            MyApplicationTheme {
                var gameState by remember { mutableStateOf(GameState.HOME) }
                var timeLeft by remember { mutableStateOf(45) }
                var gameSession by remember { mutableStateOf(0) }
                // MENU BURGER
                var showMenu by remember { mutableStateOf(false) }
                var isPaused by remember { mutableStateOf(false) }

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
                    timeLeft = 45
                    gameSession++
                }

                fun launchTutorial() {
                    gameState = GameState.TUTORIAL
                }

                fun launchCredits() {
                    gameState = GameState.CREDITS
                }


                val isCritical = timeLeft <= 5
                val infiniteTransition = rememberInfiniteTransition(label = "blinkTransition")
                val alpha by infiniteTransition.animateFloat(
                    initialValue = if (isCritical) 1f else 1f,
                    targetValue = if (isCritical) 0f else 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(500, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "alphaAnimation"
                )
                val textColor = if (isCritical) Color.Red else Color.White

                // Décompte du temps en mode PLAYING
                if (gameState == GameState.PLAYING) {
                    LaunchedEffect(gameSession, isPaused) {
                        if (gameState == GameState.PLAYING && !isPaused) {
                            while (timeLeft > 0) {
                                delay(1000L)
                                timeLeft--

                                // Vérifier si le jeu a été mis en pause pendant le comptage
                                if (isPaused) break
                            }

                            // Si le temps est écoulé et que le jeu n'est pas en pause, perdre
                            if (timeLeft <= 0 && !isPaused) {
                                gameState = GameState.LOSE
                            }
                        }
                    }
                }


                Box(Modifier.fillMaxSize()) {

                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(R.drawable.fond)
                            .decoderFactory(ImageDecoderDecoder.Factory())
                            .build(),
                        contentDescription = "Background GIF",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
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
                                    Image(
                                        painter = painterResource(id = R.drawable.icon),
                                        contentDescription = "Logo à gauche",
                                        modifier = Modifier
                                            .size(80.dp)
                                            .padding(top = 20.dp)
                                    )
                                    Button(
                                        modifier = Modifier
                                            .height(100.dp),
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
                                        modifier = Modifier
                                            .height(100.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                        onClick = { launchTutorial() }
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.tutoriel),
                                            contentDescription = "Tutoriel"
                                        )
                                    }

                                    Button(
                                        modifier = Modifier.height(50.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                        onClick = { launchCredits() }
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.credits),
                                            contentDescription = "Credits"
                                        )
                                    }
                                }
                            }
                        }
                    GameState.TUTORIAL -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.8f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.duck),//TODO icon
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

                        GameState.CREDITS -> {
                            CreditsPage(onBack = { gameState = GameState.HOME })
                        }

                        GameState.PLAYING -> {
                            Image(
                                painter = painterResource(id = R.drawable.fond_plateau),
                                contentDescription = "Image de background",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )

                            // Vue du jeu
                            game.View(modifier = Modifier.fillMaxSize())

                            // Actions et éléments supplémentaires
                            game.padAction?.let { action ->
                                Pad(
                                    Modifier
                                        .size(200.dp)
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp),
                                    action = {
                                        if (!isPaused) {
                                            action
                                        }
                                    }
                                )
                            }

                            Joystick(
                                modifier = Modifier
                                    .size(150.dp)
                                    .align(Alignment.BottomStart)
                                    .padding(26.dp)
                            ) {
                                // Ne mettre à jour la position du joystick que si le jeu n'est pas en pause
                                if (!isPaused) {
                                    game.joystickPosition = it
                                }
                            }

                            Button(
                                modifier = Modifier.align(Alignment.TopStart),
                                onClick = { gameState = GameState.HOME },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.home),
                                    contentDescription = "Retour à l'accueil",
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .size(50.dp)
                                        .clip(
                                            androidx.compose.foundation.shape.RoundedCornerShape(
                                                10.dp
                                            )
                                        )
                                )
                            }

                            // Bouton Posage de Bloc
                            Button(
                                modifier = Modifier.align(Alignment.BottomEnd),
                                onClick = {
                                    // Bloquer l'action si le jeu est en pause
                                    if (!isPaused) {
                                        game.onAction?.invoke(game)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.put),
                                    contentDescription = "Posage de Bloc",
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .size(50.dp)
                                        .clip(
                                            androidx.compose.foundation.shape.RoundedCornerShape(
                                                10.dp
                                            )
                                        )
                                )
                            }

                            // Texte du temps
                            Text(
                                text = if (isPaused) "PAUSE" else "Temps restant: $timeLeft sec",
                                color = if (isPaused) Color.Yellow else textColor,
                                style = TextStyle(
                                    fontSize = 24.sp,
                                    fontFamily = Digital7Font,
                                    fontWeight = FontWeight.Normal
                                ),
                                modifier = Modifier
                                    .alpha(if (isCritical && !isPaused) alpha else 1f)
                                    .align(Alignment.TopCenter)
                                    .padding(top = 10.dp)
                            )


                            Image(
                                painter = painterResource(id = R.drawable.icon),
                                contentDescription = "Logo à gauche",
                                modifier = Modifier
                                    .size(80.dp)
                                    .align(Alignment.CenterStart)
                                    .padding(25.dp)
                            )

                            Image(
                                painter = painterResource(id = R.drawable.icon),
                                contentDescription = "Logo à droite",
                                modifier = Modifier
                                    .size(80.dp)
                                    .align(Alignment.CenterEnd)
                                    .padding(25.dp)
                            )





                            Box(modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
                                Button(
                                    onClick = { showMenu = !showMenu },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.setting),
                                        contentDescription = "Menu",
                                        modifier = Modifier.size(50.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Son") },
                                        leadingIcon = {
                                            Image(
                                                painter = painterResource(id = if (!mute) R.drawable.volumeon else R.drawable.volumeoff),
                                                contentDescription = if (mute) "Avec son" else "Sans son",
                                                modifier = Modifier.size(24.dp)
                                            )
                                        },
                                        onClick = {
                                            mute = !mute
                                            showMenu = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (isPaused) "Reprendre" else "Pause") },
                                        leadingIcon = {
                                            Image(
                                                painter = painterResource(id = if (isPaused) R.drawable.playy else R.drawable.pause),
                                                contentDescription = if (isPaused) "Reprendre" else "Pause",
                                                modifier = Modifier.size(24.dp)
                                            )
                                        },
                                        onClick = {
                                            isPaused = !isPaused
                                            showMenu = false
                                        }
                                    )
                                }
                            }
                        }



                        GameState.LOSE -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.over),
                                    contentDescription = "Game Over",
                                    modifier =   Modifier.size(300.dp).offset(y = (9).dp),
                                )
                                Button(
                                    modifier =   Modifier.size(300.dp).offset(y = (-99).dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                    onClick = {
                                        resetGame()
                                        gameState = GameState.PLAYING
                                    }
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.recommencer),
                                        contentDescription = "Recommencer"
                                    )
                                }
                            }
                            Button(
                                modifier = Modifier.align(Alignment.TopStart),
                                onClick = { gameState = GameState.HOME },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.home),
                                    contentDescription = "Retour à l'accueil",
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .size(50.dp)
                                        .clip(
                                            androidx.compose.foundation.shape.RoundedCornerShape(
                                                10.dp
                                            )
                                        )
                                )
                            }
                        }

                        GameState.WON -> {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(R.drawable.fondgagne)
                                    .decoderFactory(ImageDecoderDecoder.Factory())
                                    .build(),
                                contentDescription = "Background GIF",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    modifier =   Modifier.size(300.dp).offset(y = (9).dp),
                                    painter = painterResource(id = R.drawable.gagne),
                                    contentDescription = "Victoire"
                                )
                                Button(
                                    modifier =   Modifier.size(300.dp).offset(y = (-99).dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                    onClick = {
                                        resetGame()
                                        gameState = GameState.PLAYING
                                    }
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.recommencer),
                                        contentDescription = "Recommencer"
                                    )
                                }
                            }
                            Button(
                                modifier = Modifier.align(Alignment.TopStart),
                                onClick = { gameState = GameState.HOME },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.home),
                                    contentDescription = "Retour à l'accueil",
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .size(50.dp)
                                        .clip(
                                            androidx.compose.foundation.shape.RoundedCornerShape(
                                                10.dp
                                            )
                                        )
                                )
                            }
                        }
                    }

                    if (gameState != GameState.PLAYING && gameState != GameState.HOME) {
                        Image(
                            painter = painterResource(id = R.drawable.icon),
                            contentDescription = "Logo à gauche",
                            modifier = Modifier
                                .size(80.dp)
                                .align(Alignment.TopCenter)
                                .padding(top = 20.dp)
                        )
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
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
