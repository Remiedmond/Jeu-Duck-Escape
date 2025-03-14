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
import fr.iutlens.mmi.demo.game.sprite.EnemySprite
import fr.iutlens.mmi.demo.game.sprite.HexTiledArea
import fr.iutlens.mmi.demo.game.sprite.contains
import fr.iutlens.mmi.demo.game.sprite.get
import fr.iutlens.mmi.demo.game.sprite.hexTiledArea
import fr.iutlens.mmi.demo.game.sprite.spriteListOf
import fr.iutlens.mmi.demo.game.sprite.toMutableTileMap
import fr.iutlens.mmi.demo.game.transform.Constraint
import fr.iutlens.mmi.demo.game.transform.GenericTransform
import fr.iutlens.mmi.demo.ui.theme.MyApplicationTheme
import fr.iutlens.mmi.demo.utils.distanceMap
import fr.iutlens.mmi.demo.utils.loadSpritesheet

fun HexTiledArea.possible(x: Float, y: Float, xOld: Float, yOld: Float, sprite2: BasicSprite): Boolean {
    val (i, j) = this.getCoordIJ(x, y)
    val (iOld, jOld) = this.getCoordIJ(xOld, yOld)

    val (sprite2I, sprite2J) = this.getCoordIJ(sprite2.x, sprite2.y)
    if (i == sprite2I && j == sprite2J) return false

    if (i !in 0..<sizeX || j !in 0..<sizeY) return false
    if (i == iOld && j == jOld) return true
    val code = get(i, j)
    return code == "o.".indexOf(".")
}

fun makeGameB(): Game {
    val map = """
        .o.........
        .....o.....
        .o.......o.
        ..o....o...
        ......o....
        ......o....
        .o.........
        .....o.....
        .o.......o.
        ..o....o...
        ......o....
        ......o....
        """.trimIndent().toMutableTileMap("o.")

    val tileMap = R.drawable.hex.hexTiledArea(map)
    val distance = tileMap.distanceMap{ i,j -> get(i,j) == 1}
    val sprite1 = BasicSprite(R.drawable.perso, 6f * tileMap.w, 3f * tileMap.h)
    val sprite2 = EnemySprite(R.drawable.duck, 6f * tileMap.w, 2f * tileMap.h, distanceMap = distance, speed = 0.005f)

    val game = Game(
        background = tileMap,
        spriteList = spriteListOf(sprite1, sprite2),
        transform = GenericTransform(Constraint.Fill(tileMap)),
        onAction = {
            val (i, j) = tileMap.getCoordIJ(sprite1.x, sprite1.y)
            if (map.contains(i to j)) {
                map[i, j] = 1 - map[i, j]
                distance.update()
            }
        }

    )

    game.animationDelayMs = 50
    game.update = {
        it.joystickPosition?.let { position ->
            if (!position.isCentered) {
                val newX = sprite1.x + position.x * tileMap.w / 4
                val newY = sprite1.y + position.y * tileMap.h / 4

                if (tileMap.possible(newX, newY, sprite1.x, sprite1.y, sprite2)) {
                    sprite1.x = newX
                    sprite1.y = newY
                } else {
                    val slideX = sprite1.x + position.x * tileMap.w / 8
                    val slideY = sprite1.y + position.y * tileMap.h / 8

                    if (tileMap.possible(slideX, sprite1.y, sprite1.x, sprite1.y, sprite2)) {
                        sprite1.x = slideX
                    } else if (tileMap.possible(sprite1.x, slideY, sprite1.x, sprite1.y, sprite2)) {
                        sprite1.y = slideY
                    }
                }
            }
        }
        sprite2.update()
        it.invalidate()
    }

    return game
}

@Preview(showBackground = true, widthDp = 800, heightDp = 400)
@Composable
fun GameBPreview() {
    LocalContext.current.loadSpritesheet(R.drawable.hex, 2, 1)
    LocalContext.current.loadSpritesheet(R.drawable.perso, 2, 1)
    LocalContext.current.loadSpritesheet(R.drawable.duck, 4, 1)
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
