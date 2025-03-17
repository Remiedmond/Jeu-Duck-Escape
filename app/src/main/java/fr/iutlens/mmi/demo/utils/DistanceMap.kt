package fr.iutlens.mmi.demo.utils

import android.util.Log
import fr.iutlens.mmi.demo.game.sprite.HexTiledArea
import fr.iutlens.mmi.demo.game.sprite.Sprite
import fr.iutlens.mmi.demo.game.sprite.TileMap
import fr.iutlens.mmi.demo.game.sprite.TiledArea
import fr.iutlens.mmi.demo.game.sprite.contains
import kotlin.math.floor

/**
 * Distance map
 * table des distances à la cible pour chaque position atteignable
 * @property map
 * @property target
 * @property neighbor
 * @constructor Create empty Distance map
 */
class DistanceMap(val map : HexTiledArea,
                  val neighbor : (pos : Pair<Int,Int>, visit : (Pair<Int,Int>)-> Unit)-> Unit,
                  val valid : TileMap.(Int,Int) -> Boolean
    ) {
    private val distance = mutableMapOf<Pair<Int,Int>,Int>()

    // Accès aux distance

    operator fun get(pos : Pair<Int,Int>) : Int? = distance[pos]
    operator fun get(i : Int, j : Int) : Int? = distance[i to j]

    operator fun contains(pos : Pair<Int,Int>) = pos in distance

    /**
     * Next
     * Trouve parmis les cases voisines celle qui est le plus proche de la cible et la retourne
     * @param pos
     * @return null si cible pas atteignable ou déjà atteinte
     */
    fun next(pos : Pair<Int,Int>) : Pair<Int,Int>? {
        val list = mutableListOf<Pair<Pair<Int,Int>,Int>>()
        neighbor(pos){n ->
            get(n)?.let {  list.add(n to it) } }
        val best =   list.minByOrNull { it.second } ?: return null
        val current = get(pos)
        if (current != null && best.second>current) return null
        Log.d("next", pos.toString()+"->"+best.first.toString())
        return best.first
    }

    override fun toString() : String{
      var result = ""

        for (j in 0..<map.sizeY) {
            for (i in 0..<map.sizeX){
                val value = distance.get(i to j)
                result+= if (value == null) "x " else (value.toString(16))+" "
            }
            result += "\n"
        }

      return result
    }

    /**
     * Update
     * Recalcule la table des distances
     */
    fun update(){
        distance.clear()

        var current = mutableListOf<Pair<Int,Int>>()
        for(i in 0..<map.sizeX)
            for(j in 0..<map.sizeY)
                if (map.bord(i,j) && map.valid(i,j)) {
                    val pos = i to j
                    distance[pos] = 0
                    current.add(pos)
                }
        var d= 0
        while (current.isNotEmpty()){
            d++
            val next = mutableListOf<Pair<Int,Int>>()
            for(pos in current){
                neighbor(pos){ n ->
                    if (n !in distance){
                         distance[n] = d
                        next.add(n)
                    }
                }
            }
            current = next
        }

        Log.d("Distance", toString())
    }

    init {
        update()
    }
}



/**
 * Neighbor
 * retourne une fonction qui parcours les voisins valides (par défaut : tous)
 * @param valid
 * @receiver
 */
fun TileMap.neighbor(valid : TileMap.(Int,Int) -> Boolean = { _,_ ->true}) =
{pos : Pair<Int,Int>, visit : (Pair<Int,Int>)-> Unit  ->

        var i = pos.first
        val j = pos.second

    fun test(a : Int, b: Int) {
        if (contains(a to b)  && this.valid(a,b)) visit(a to b)
    }

    test(i+1,j)
    test(i-1,j)
    test(i,j-1)
    test(i, j+1)
    if (j%2 == 0) {
        test(i-1,j-1)
        test(i-1,j+1)
    } else {
        test(i+1,j-1)
        test(i+1,j+1)
    }
}
fun TileMap.bord(i : Int, j : Int) : Boolean{
    var cpt = 0
    neighbor()(i to j){ cpt++}
    return cpt != 6
 }
/**
 * Distance map
 * Construit la table des distance, avec comme paramètre la cible et une fonction indiquant
 * si une case est valide
 * @param target
 * @param valid
 * @receiver
 */
fun HexTiledArea.distanceMap( valid : TileMap.(Int,Int) -> Boolean) =
    DistanceMap(this,  this.neighbor(valid), valid)
