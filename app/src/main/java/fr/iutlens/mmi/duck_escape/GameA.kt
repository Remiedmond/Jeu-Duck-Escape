package fr.iutlens.mmi.duck_escape


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.iutlens.mmi.duck_escape.game.Game
import fr.iutlens.mmi.duck_escape.game.sprite.BasicSprite
import fr.iutlens.mmi.duck_escape.game.sprite.compose
import fr.iutlens.mmi.duck_escape.game.sprite.spriteListOf
import fr.iutlens.mmi.duck_escape.game.sprite.tiledArea
import fr.iutlens.mmi.duck_escape.game.sprite.toMutableTileMap
import fr.iutlens.mmi.duck_escape.game.transform.Constraint
import fr.iutlens.mmi.duck_escape.game.transform.GenericTransform
import fr.iutlens.mmi.duck_escape.utils.Music
import fr.iutlens.mmi.duck_escape.utils.loadSpritesheet

private const val listeCode = "!-^¨I" +
        "'_HTJ" +
        "|.() " +
        "L#[] "

fun makeGameA(): Game {
    val map = """
            ----^------^-----^--^¨--¨-------¨--
            ____H______H_____H__HT__T_______T__
            ...................................
            ...................................
            !---^-I----^-I---^-|..L-¨----!--¨--
            '___H_J____H_J___H_|..L_T____'__T__
            |.....L......L.....|..L......|.....
            |.....L......L.....|..L......|.....
            !--()----()----()--|..L--()----()--
            '__[]____[]____[]__|..L__[]____[]__
            ###################!^¨I############
            ###################'HTJ############
        """.trimIndent().toMutableTileMap(
        listeCode
    )

    val doubleMap = map.compose(0,map.sizeY,map) // Etend map en ajoutant une copie de map en 0,map.sizeY
    val tileMap = R.drawable.decor.tiledArea(doubleMap)
    val sprite = BasicSprite(R.drawable.perso,3.5f*tileMap.w,2f*tileMap.h)
    return Game(background = tileMap,
        spriteList = spriteListOf(sprite),
        transform = GenericTransform(
            Constraint.Center(sprite), // sprite est centré (horizontalement)
            Constraint.Focus(tileMap,sprite,12), // sprite est centré (verticalement), et on affiche au moins 8 cases
            tileMap // La vue reste dans tileMap (on ne déborde pas, donc pas de bord noir)
        )
    ).apply {
        padAction = {(dx,dy) ->
            val nextX = sprite.x + dx * tileMap.w
            val nextY = sprite.y + dy * tileMap.h
           // if (tileMap.possible(nextX,nextY)){
                sprite.x = nextX
                sprite.y = nextY
                invalidate()
          //  }

        }
        Music.playSound(R.raw.message)
        invalidate()

    }

}
/*
fun TiledArea.possible(x: Float, y: Float): Boolean {
    val i =  floor(x / w).toInt()
    val j =  floor(y / h).toInt()
    if ( i !in 0..< sizeX || j !in 0 ..< sizeY) return false
    val code = get(i,j)
    return code == listeCode.indexOf(".")
}*/


@Preview(showBackground = true)
@Composable
fun GameAPreview() {
    LocalContext.current.loadSpritesheet(R.drawable.decor, 5, 4,1)
    LocalContext.current.loadSpritesheet(R.drawable.perso, 3, 1)
    val game = makeGameA()
    Box(Modifier.fillMaxSize()){
        game.View(modifier = androidx.compose.ui.Modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Black))
        val action = game.padAction ?: return@Box
        Pad(
            Modifier
                .size(200.dp)
                .align(Alignment.BottomStart)
                .padding(16.dp),
            action = action
        )
    }
}
