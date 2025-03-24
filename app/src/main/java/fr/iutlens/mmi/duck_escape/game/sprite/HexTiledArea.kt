package fr.iutlens.mmi.duck_escape.game.sprite

import android.graphics.RectF
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import fr.iutlens.mmi.duck_escape.utils.SpriteSheet

/**
 * Une tiled area représente une grille de sprite définie à partir d'une feuille de sprite
 * et d'un tableau à deux dimensions (data) de numéros de sprite. Dans chaque case de la grille, le
 * sprite avec le numéro indiqué est dessiné.
 * Un objet de la classe TiledArea peut être utilisé comme un Sprite (on peut donc le dessiner)
 * et comme une TileMap (on peut accéder au contenu de chaque case, aux dimensions etc...)
 *
 *
 *
 *
 * @property sprite feuille de sprite
 * @property data indices dans la feuille
 * @constructor Crée une grille de sprite à partir de la feuille de sprite (spriteSheet) et d'un
 * tableau des numéros de sprites (data)
 */
class HexTiledArea(private val sprite: SpriteSheet, private val data: TileMap) : Sprite, TileMap by data {
    /**
     * W largeur d'une case, en pixels
     */
    val w  = sprite.spriteWidth-1

    /**
     * H hauteur d'une case, en pixels
     */
    val h  = sprite.spriteHeight-1

    fun getCoordXY(i :Int, j : Int) : Pair<Float,Float>{
        val x = (if ((j%2)==1) i+0.5f else i.toFloat())*w
        val y = j*0.75f*h
        return x to y
    }

    fun getCoordXYCenter(i : Int, j : Int) : Pair<Float,Float>{
        val (x,y) = getCoordXY(i,j)
        return (x+w/2) to (y + h/2)
    }

    fun getCoordIJ(x : Float, y : Float) : Pair<Int,Int>{
        val a = (2*x) / w
        val b = (4*y) / h
        val aInt = a.toInt()
        val bInt = b.toInt()
        var j = bInt /3
        var i = (aInt -j%2) /2
        if (bInt%3 == 0){
            val d = if (aInt%2 == j%2) 1-a+aInt else a-aInt
            if (b-bInt <d){
                i += (1-aInt%2)*(j%2) - (1-aInt%2)*(1-j%2)
                j--
            }
        }
        return i to j
    }

    override fun paint(drawScope: DrawScope, elapsed: Long) {
        val rect = boundingBox
        drawScope.clipRect(rect.left,rect.top,rect.right,rect.bottom) {
        for (j in 0 until sizeY) {
            for (i in 0 until sizeX) {
                val (x,y) = getCoordXY(i,j)
                sprite.paint(this, data[i, j], x,y)
            }
        }
        }
    }
// Pour modifier la taille de la zone de jeu, vous pouvez ajuster les valeurs suivantes :
    val extraWidth = 500f
    val extraHeight = 200f

    override val boundingBox = RectF(
        w / 2f - extraWidth / 2,  // Décalage à gauche
        h / 4f - extraHeight / 2, // Décalage en haut
        ((sizeX * 2) * w) / 2f + extraWidth / 2,  // Décalage à droite
        ((sizeY * 3) * h) / 4f + extraHeight / 2  // Décalage en bas
    )
// Fin de la zone de modification de taille de la zone de jeu
    override fun update() {
    }
}

/**
 * Retourne une TiledArea construite sur la feuille de sprite et un tableau
 *
 * @param data
 */
fun SpriteSheet.hexTiledArea(data: TileMap) = HexTiledArea(this,data)

/**
 * Retourne une TiledArea construite sur la feuille de sprite et le tableau
 *
 * @param data
 */
fun Int.hexTiledArea(data: TileMap) = SpriteSheet[this]!!.hexTiledArea(data)