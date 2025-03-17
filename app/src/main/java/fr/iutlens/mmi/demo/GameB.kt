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

fun makeGameB(onWin: (() -> Unit)? = null): Game {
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
    val heros = BasicSprite(R.drawable.perso, 6f * tileMap.w, 3f * tileMap.h)
    val canard = EnemySprite(R.drawable.duck, 5f * tileMap.w, 5f * tileMap.h, distanceMap = distance, speed = 0.05f)

    val game = Game(
        background = tileMap,
        spriteList = spriteListOf(heros, canard),
        transform = GenericTransform(Constraint.Fill(tileMap)),
        onAction = {
            val (i, j) = tileMap.getCoordIJ(heros.x, heros.y)
            if (map.contains(i to j)) {
                map[i, j] = 1 - map[i, j]
                distance.update()
                canard.forceMove()

                // Vérifie si le canard est bloqué après le mouvement forcé
                val neighbors = listOf(
                    i - 1 to j,
                    i + 1 to j,
                    i to j - 1,
                    i to j + 1,
                    i - 1 to j + 1,
                    i + 1 to j - 1
                )
                val (canardI, canardJ) = tileMap.getCoordIJ(canard.x, canard.y)
                val isTrapped = neighbors.all { (ni, nj) ->
                    ni !in 0 until tileMap.sizeX || nj !in 0 until tileMap.sizeY || map[ni, nj] != 1
                }

                if (isTrapped) {
                    onWin?.invoke()
                }
            }
        }
    )

    game.animationDelayMs = 50
    game.update = {
        it.joystickPosition?.let { position ->
            if (!position.isCentered) {
                val newX = heros.x + position.x * tileMap.w / 4
                val newY = heros.y + position.y * tileMap.h / 4

                if (tileMap.possible(newX, newY, heros.x, heros.y, canard)) {
                    heros.x = newX
                    heros.y = newY
                } else {
                    val slideX = heros.x + position.x * tileMap.w / 8
                    val slideY = heros.y + position.y * tileMap.h / 8

                    if (tileMap.possible(slideX, heros.y, heros.x, heros.y, canard)) {
                        heros.x = slideX
                    } else if (tileMap.possible(heros.x, slideY, heros.x, heros.y, canard)) {
                        heros.y = slideY
                    }
                }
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
