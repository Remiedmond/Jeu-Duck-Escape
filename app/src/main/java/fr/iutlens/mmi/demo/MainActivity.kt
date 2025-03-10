package fr.iutlens.mmi.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import fr.iutlens.mmi.demo.utils.Music.mute
import fr.iutlens.mmi.demo.ui.theme.MyApplicationTheme
import fr.iutlens.mmi.demo.utils.Music
import fr.iutlens.mmi.demo.utils.loadSound

import fr.iutlens.mmi.demo.utils.loadSpritesheet

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadSpritesheet(R.drawable.decor, 5, 4, 1)
        loadSpritesheet(R.drawable.perso, 3, 1)
        loadSpritesheet(R.drawable.hex, 2, 1)

        loadSound(R.raw.message)

        val gameA = makeGameA()
        val gameB = makeGameB()
        val gameC = makeGameC()

        setContent {
            MyApplicationTheme {
                var game by remember{ mutableStateOf(gameA) }
                Box(Modifier.fillMaxSize()){
                    // Image de fond dans le jeu
                    Image(
                        painter = painterResource(id = R.drawable.ferme),
                        contentDescription = "Background Image",
                        modifier = Modifier.fillMaxSize()
                    )

                    game.View(modifier = Modifier.fillMaxSize())

                    game.padAction?.let { action ->
                        Pad(
                            Modifier
                                .size(200.dp)
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            action = action)
                    }
                    if (game != gameA){
                        Joystick(modifier = Modifier
                            .size(200.dp)
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                            ) { game.joystickPosition = it }
                    }
                }
                Row( horizontalArrangement = Arrangement.SpaceBetween){
                    Button(modifier = Modifier.padding(4.dp), onClick = { game = gameA }) {
                        Text(text = "Game A")
                    }
                    Button(modifier = Modifier.padding(4.dp), onClick = { game = gameB }) {
                        Text(text = "Game B")
                    }
                    Button(modifier = Modifier.padding(4.dp), onClick = { game = gameC }) {
                        Text(text = "Game C")
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(modifier = Modifier.padding(8.dp), onClick = { mute = !mute }) {
                        Icon(painter = painterResource(id =
                        if (!mute) android.R.drawable.ic_lock_silent_mode
                        else android.R.drawable.ic_lock_silent_mode_off),"")
                    }
                }
                Music(id = R.raw.jungle)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        mute = true
    }
}


