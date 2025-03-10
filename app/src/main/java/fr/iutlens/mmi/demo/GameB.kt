package fr.iutlens.mmi.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.iutlens.mmi.demo.game.Game
import fr.iutlens.mmi.demo.game.sprite.BasicSprite
import fr.iutlens.mmi.demo.game.sprite.contains
import fr.iutlens.mmi.demo.game.sprite.get
import fr.iutlens.mmi.demo.game.sprite.hexTiledArea
import fr.iutlens.mmi.demo.game.sprite.mutableSpriteListOf
import fr.iutlens.mmi.demo.game.sprite.spriteListOf
import fr.iutlens.mmi.demo.game.sprite.toMutableTileMap
import fr.iutlens.mmi.demo.game.transform.Constraint
import fr.iutlens.mmi.demo.game.transform.GenericTransform
import fr.iutlens.mmi.demo.ui.theme.MyApplicationTheme
import fr.iutlens.mmi.demo.utils.loadSpritesheet

fun makeGameB(): Game {
    val map = """
        ......o.....o.o......
        ....o.o......o.o......
        .o...o.........o.o......
        ..o...o.......o.o......
        ......o..........o.o......
        ......o......o.o......
        ......................
        ..........................
        """.trimIndent().toMutableTileMap("o.")
    val tileMap = R.drawable.hex.hexTiledArea(map)
    val sprite = BasicSprite(R.drawable.perso, 11f * tileMap.w, 3f * tileMap.h)

    val game = Game(
        background = tileMap,
        spriteList = spriteListOf(sprite),
        transform = GenericTransform(Constraint.Fill(tileMap))
    ) { (x, y) ->
        val (i, j) = tileMap.getCoordIJ(x, y)
        if (map.contains(i to j)) map[i, j] = 1 - map[i, j]
    }

    game.animationDelayMs = 20
    game.update = {
        it.joystickPosition?.let { position ->
            if (!position.isCentered) {
                sprite.x += position.x * tileMap.w / 4
                sprite.y += position.y * tileMap.h / 4
            }
        }
        it.invalidate()
    }

    return game
}

@Preview(showBackground = true, widthDp = 800, heightDp = 400)
@Composable
fun GameBPreview() {
    LocalContext.current.loadSpritesheet(R.drawable.hex, 2, 1)
    LocalContext.current.loadSpritesheet(R.drawable.perso, 3, 1)
    val game = makeGameB()
    MyApplicationTheme {
        Box(Modifier.fillMaxSize()) {
            game.View(modifier = Modifier
                .fillMaxSize()
                .background(Color.Black))

            Joystick(modifier = Modifier
                .size(200.dp)
                .align(Alignment.BottomStart)
                .padding(16.dp)) { game.joystickPosition = it }
        }
    }
}
