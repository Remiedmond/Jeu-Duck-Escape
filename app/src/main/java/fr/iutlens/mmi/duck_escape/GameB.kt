package fr.iutlens.mmi.duck_escape

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.RectF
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
import fr.iutlens.mmi.duck_escape.game.Game
import fr.iutlens.mmi.duck_escape.game.sprite.ArrayTileMap
import fr.iutlens.mmi.duck_escape.game.sprite.BasicSprite
import fr.iutlens.mmi.duck_escape.game.sprite.EnemySprite
import fr.iutlens.mmi.duck_escape.game.sprite.HexTiledArea
import fr.iutlens.mmi.duck_escape.game.sprite.contains
import fr.iutlens.mmi.duck_escape.game.sprite.hexTiledArea
import fr.iutlens.mmi.duck_escape.game.sprite.mutableSpriteListOf
import fr.iutlens.mmi.duck_escape.game.sprite.spriteListOf
import fr.iutlens.mmi.duck_escape.game.sprite.toMutableTileMap
import fr.iutlens.mmi.duck_escape.game.transform.Constraint
import fr.iutlens.mmi.duck_escape.game.transform.GenericTransform
import fr.iutlens.mmi.duck_escape.ui.theme.MyApplicationTheme
import fr.iutlens.mmi.duck_escape.utils.distanceMap
import fr.iutlens.mmi.duck_escape.utils.loadSpritesheet
import kotlinx.coroutines.*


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

// Function to check if the duck is surrounded by blocks
fun HexTiledArea.isDuckSurrounded(duckSprite: EnemySprite): Boolean {
    val (duckI, duckJ) = this.getCoordIJ(duckSprite.x, duckSprite.y)

    // Check all 6 directions in a hexagonal grid
    val directions = listOf(
        Pair(-1, 0), Pair(-1, 1), Pair(0, 1),
        Pair(1, 0), Pair(1, -1), Pair(0, -1)
    )

    // Check if all surrounding tiles are blocked (either by walls or obstacles)
    return directions.all { (di, dj) ->
        val ni = duckI + di
        val nj = duckJ + dj

        // Check if the position is out of bounds or has an obstacle
        ni !in 0..<sizeX || nj !in 0..<sizeY || get(ni, nj) == "o.".indexOf("o")
    }
}

// ça c'est la function qui permet de savoir si il y a collision entre deux sprites
fun checkCollision(sprite1: BasicSprite, sprite2: BasicSprite): Boolean {
    return RectF.intersects(sprite1.boundingBox, sprite2.boundingBox)
}
// C'est la function qui ce déclenche quand il y a collision entre le héros et un bonus
fun triggerBonusEffect(bonus: BasicSprite, enemy: EnemySprite) {
    enemy.freeze(2000)
}

fun randomBlockBonusEffect(tileMap: HexTiledArea, map: ArrayTileMap) {
    // Liste des positions valides où des blocs peuvent être placés
    val validPositions = mutableListOf<Pair<Int, Int>>()

    // Parcourir toutes les cases pour trouver celles qui sont des herbes
    for (i in 0 until tileMap.sizeX) {
        for (j in 0 until tileMap.sizeY) {
            if (tileMap.get(i, j) == "o.".indexOf(".")) {
                validPositions.add(i to j)
            }
        }
    }

    // Mélanger les positions pour les rendre aléatoires
    validPositions.shuffle()

    // Placer les blocs sur les 3 premières positions disponibles
    validPositions.take(3).forEach { (i, j) ->
        map[i, j] = "o.".indexOf("o") // Remplacement de l'herbe par un bloc
    }

    // Mettre à jour la carte
    tileMap.distanceMap { i, j -> map[i, j] == 1 }.update()
}


    fun makeGameB(onGameEnd: (Boolean) -> Unit): Game {
        fun generateRandomMap(rows: Int, cols: Int, blockCount: Int = 20): String {
            val totalCells = rows * cols
            require(blockCount <= totalCells) { "Trop de blocs pour la taille de la map." }

            // Création d'une liste avec 'o' * blockCount et '.' pour le reste
            val cells = MutableList(totalCells) { '.' }
            repeat(blockCount) {
                var index: Int
                do {
                    index = (0 until totalCells).random()
                } while (cells[index] == 'o')
                cells[index] = 'o'
            }

            // Formater la liste en lignes
            return cells.chunked(cols).joinToString("\n") { it.joinToString("") }
        }
        val mapString = generateRandomMap(12, 11, 20).trimIndent()
        val map = mapString.toMutableTileMap("o.")


    val tileMap = R.drawable.hex.hexTiledArea(map)
    val distance = tileMap.distanceMap{ i,j -> get(i,j) == 1}
    val heros = BasicSprite(R.drawable.perso, 6f * tileMap.w, 3f * tileMap.h)
    val canard = EnemySprite(R.drawable.duck, 5f * tileMap.w, 5f * tileMap.h, distanceMap = distance, speed = 0.05f)
    // Ici on génére le bonus en utilisant la méthode hexTiledArea puis on le limite à la taille de la zone de jeu et on l'empêche de se générer sur des blocs
    val corde = mutableSpriteListOf<BasicSprite>()

        GlobalScope.launch {
            repeat(1) {
                var x: Float
                var y: Float
                var attempts = 0
                val maxAttempts = 100

                do {
                    x = (tileMap.sizeX * Math.random()).toFloat() * tileMap.w
                    y = (tileMap.sizeY * Math.random()).toFloat() * tileMap.h
                    val (i, j) = tileMap.getCoordIJ(x, y)
                    attempts++
                } while (
                    (!tileMap.possible(x, y, x, y, canard) || map[i, j] == 0)
                    && attempts < maxAttempts
                )

                if (attempts < maxAttempts) {
                    val randomDelay = (5000..40000).random().toLong()
                    delay(randomDelay)
                    val newSprite = BasicSprite(
                        R.drawable.corde,
                        x,
                        y
                    )
                    corde.add(newSprite)
                }
            }
        }

        val bois =  mutableSpriteListOf<BasicSprite>()
        GlobalScope.launch {
        repeat(1) {
            var x: Float
            var y: Float
            var attempts = 0
            val maxAttempts = 100

            do {
                x = (tileMap.sizeX * Math.random()).toFloat() * tileMap.w
                y = (tileMap.sizeY * Math.random()).toFloat() * tileMap.h
                val (i, j) = tileMap.getCoordIJ(x, y)
                attempts++
            } while (
                (!tileMap.possible(x, y, x, y, canard) || map[i, j] == 0)
                && attempts < maxAttempts
            )

            if (attempts < maxAttempts) {
                val randomDelay = (2000..30000).random().toLong()
                delay(randomDelay)
                val newSprite = BasicSprite(
                    R.drawable.bois,
                    x,
                    y
                )
                bois.add(newSprite)
            }
        }
}




        val game = Game(
        background = tileMap,
        spriteList = spriteListOf(heros, canard, corde, bois),
        transform = GenericTransform(Constraint.Fill(tileMap)),
        onAction = {
            val (i, j) = tileMap.getCoordIJ(heros.x, heros.y)
            if (map.contains(i to j)) {
                map[i, j] = 1 - map[i, j]
                distance.update()

                if (canard.won()) onGameEnd(false)
                if (canard.lose()) onGameEnd(true)
                canard.forceMove()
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
        // Ici on vérifie s'il y a collision entre le héros et les duckBlocks
        val toRemove = mutableListOf<BasicSprite>()
        corde.forEach { duckBlock ->
            if (checkCollision(heros, duckBlock)) {
                toRemove += duckBlock
                triggerBonusEffect(duckBlock, canard)
                return@forEach
            }
        }
        corde.removeAll(toRemove)

        val removebonus2 = mutableListOf<BasicSprite>()
        bois.forEach { bonus ->
            if (checkCollision(heros, bonus)) {
                removebonus2 += bonus
                randomBlockBonusEffect(tileMap, map)
                return@forEach
            }
        }

        bois.removeAll(removebonus2)

        // Check if duck is surrounded on every frame
        if (tileMap.isDuckSurrounded(canard)) {
         //   onWin?.invoke()
        }
        it.invalidate()
    }
        canard.forceMove()
    return game
}

@Preview(showBackground = true, widthDp = 800, heightDp = 400)
@Composable
fun GameBPreview() {
    LocalContext.current.loadSpritesheet(R.drawable.hex, 2, 1)
    LocalContext.current.loadSpritesheet(R.drawable.perso, 2, 1)
    LocalContext.current.loadSpritesheet(R.drawable.corde, 1, 1)
    LocalContext.current.loadSpritesheet(R.drawable.bois, 1, 1)
    LocalContext.current.loadSpritesheet(R.drawable.duck, 4, 1)
    val game = makeGameB{}
    MyApplicationTheme {
        (LocalContext.current as Activity).requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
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