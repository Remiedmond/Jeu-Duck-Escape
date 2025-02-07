package fr.iutlens.mmi.demo


import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import fr.iutlens.mmi.demo.game.Game
import fr.iutlens.mmi.demo.ui.theme.MyApplicationTheme
import fr.iutlens.mmi.demo.game.sprite.BasicSprite
import fr.iutlens.mmi.demo.game.sprite.Sprite
import fr.iutlens.mmi.demo.game.sprite.contains
import fr.iutlens.mmi.demo.game.sprite.get
import fr.iutlens.mmi.demo.game.sprite.hexTiledArea
import fr.iutlens.mmi.demo.game.sprite.mutableSpriteListOf
import fr.iutlens.mmi.demo.game.sprite.spriteListOf
import fr.iutlens.mmi.demo.game.sprite.tiledArea
import fr.iutlens.mmi.demo.game.sprite.toMutableTileMap
import fr.iutlens.mmi.demo.game.transform.Constraint
import fr.iutlens.mmi.demo.game.transform.FitTransform
import fr.iutlens.mmi.demo.game.transform.GenericTransform
import fr.iutlens.mmi.demo.utils.SpriteSheet
import fr.iutlens.mmi.demo.utils.loadSpritesheet

fun makeGameB(): Game {
    val map = """
        ......o..........o.o......
        ....o.o..........o.o......
        .o...o...........o.o......
        ..o...o..........o.o......
        ......o..........o.o......
        ......o..........o.o......
        ......o..........o.o......
        ......o..........o.o......
        .o...o...........o.o......
        ..o...o..........o.o......
        ......o..........o.o......
        ......o..........o.o......
        ......o..........o.o......
        """.trimIndent().toMutableTileMap("o.")
    val tileMap = R.drawable.hex.hexTiledArea(map)
    val sprite = BasicSprite(R.drawable.perso,3.5f*tileMap.w,2f*tileMap.h)
    val list = mutableSpriteListOf<BasicSprite>() // Notre liste de sprites


    val game = Game(background = tileMap,
        spriteList = spriteListOf(sprite),
        transform = GenericTransform(
            Constraint.Center(sprite),
            Constraint.Fill(tileMap),

        )

    ){ (x,y) ->
        val (i,j) = tileMap.getCoordIJ(x,y)
        if (map.contains(i to j)) map[i,j] = 1- map[i,j]
    }

    var current : Sprite? = null

    game.onDragStart = { (x,y) ->
        current = list[x, y]
    }

    game.onDragMove = { (x,y)->
        (current as? BasicSprite)?.let {
            it.x = x
            it.y = y
            game.invalidate()
        }
    }

    return game
}



@Preview(
    showBackground = true,
    widthDp = 800,
    heightDp = 400
)
@Composable
fun GameBPreview() {
    LocalContext.current.loadSpritesheet(R.drawable.hex, 2, 1)
    LocalContext.current.loadSpritesheet(R.drawable.perso, 3, 1)
    val game = makeGameB()
    MyApplicationTheme {
        game.View(modifier = Modifier.fillMaxSize())
    }
}