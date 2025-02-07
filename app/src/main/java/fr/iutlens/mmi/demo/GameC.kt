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
import fr.iutlens.mmi.demo.ui.theme.MyApplicationTheme
import fr.iutlens.mmi.demo.game.sprite.get
import fr.iutlens.mmi.demo.game.sprite.mutableSpriteListOf
import fr.iutlens.mmi.demo.game.sprite.spriteListOf
import fr.iutlens.mmi.demo.game.sprite.tiledArea
import fr.iutlens.mmi.demo.game.sprite.toMutableTileMap
import fr.iutlens.mmi.demo.game.sprite.toSprite
import fr.iutlens.mmi.demo.game.transform.Constraint
import fr.iutlens.mmi.demo.game.transform.FitTransform
import fr.iutlens.mmi.demo.game.transform.FocusTransform
import fr.iutlens.mmi.demo.game.transform.GenericTransform
import fr.iutlens.mmi.demo.utils.Music
import fr.iutlens.mmi.demo.utils.SpriteSheet
import fr.iutlens.mmi.demo.utils.loadSpritesheet

fun makeGameC(): Game {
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
        "!-^¨I" +
                "'_HTJ" +
                "|.() " +
                "L#[] ")
    val tileMap = R.drawable.decor.tiledArea(map)

    val sprite = BasicSprite(R.drawable.perso,3.5f*tileMap.w,2f*tileMap.h)
    val game = Game(background = tileMap,
        spriteList = spriteListOf(sprite),
        transform = GenericTransform(
            Constraint.Focus(tileMap,sprite,10)
        )
    )


    game.animationDelayMs = 20
    game.update = { it ->
        it.joystickPosition?.let { position ->
            if (!position.isCentered){
                sprite.x += position.x*tileMap.w/4
                sprite.y += position.y*tileMap.h/4
            }
        }
        it.invalidate()
    }
    game.animationDelayMs = 20

    return game
}


@Preview(showBackground = true)
@Composable
fun GameCPreview() {
    LocalContext.current.loadSpritesheet(R.drawable.decor, 5, 4)
    LocalContext.current.loadSpritesheet(R.drawable.perso, 3, 1)
    val game = makeGameC()
    MyApplicationTheme {
        Box(Modifier.fillMaxSize()){
            game.View(modifier = Modifier
                .fillMaxSize()
                .background(Color.Black))

                Joystick(modifier = Modifier
                    .size(200.dp)
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                ) { game.joystickPosition = it }
            }
        }
}