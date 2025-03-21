        package fr.iutlens.mmi.demo.game.sprite

        import fr.iutlens.mmi.demo.utils.DistanceMap
        import kotlin.math.floor

        /**
         * Enemy sprite
         * Un ennemi se dirigeant toujours vers sa cible (en utilisant une table des distances fournie)
         * @property distanceMap
         * @property speed
         * @constructor
         *
         * @param id
         * @param x
         * @param y
         */
        class EnemySprite(id: Int,
                          x: Float,
                          y: Float,
                          val distanceMap: DistanceMap,
                          var speed: Float = 0.1f) : BasicSprite(id, x, y) {
            private var target: Pair<Int, Int>? = null
            var dx = 0f
            var dy = 0f
            var progress = 0f
            var isFrozen = false
            private var freezeEndTime: Long = 0L

            fun freeze(durationMillis: Long) {
                isFrozen = true
                freezeEndTime = System.currentTimeMillis() + durationMillis
            }

            private fun checkFreeze() {
                if (isFrozen && System.currentTimeMillis() >= freezeEndTime) {
                    isFrozen = false
                }
            }


            /**
             * Forces the enemy to move one tile immediately
             */
            fun forceMove() {
                checkFreeze()
                if (isFrozen) {
                    return
                }
                checkFreeze()

                // Reset current movement if any
                target = null
                progress = 0f

                // Find next position and move there immediately
                val (i, j) = distanceMap.map.getCoordIJ(x, y)
                distanceMap.next(i to j)?.let { nextPos ->
                    val (newX, newY) = distanceMap.map.getCoordXYCenter(nextPos.first, nextPos.second)
                    x = newX
                    y = newY
                }
            }

            override fun update() {
                checkFreeze()
                if (isFrozen) {
                    return
                }
                if (target == null) { // Si pas de cible atteignable, on en cherche une
                    val (i, j) = distanceMap.map.getCoordIJ(x, y)
                    target = distanceMap.next(i to j)?.also { // calcule la direction vers la prochaine case
                        val (newX, newY) = distanceMap.map.getCoordXYCenter(it.first, it.second)
                        dx = (newX - x) * speed
                        dy = (newY - y) * speed
                    }
                }
                if (target != null) { // on se déplace
                    x += dx
                    y += dy
                    progress += speed

                    if (progress >= 1f) { // si on a atteint la prochaine case, il faudra recalculer la direction
                        progress = 0f
                        target = null
                    }
                }
            }

            fun won() = distanceMap.get(distanceMap.map.getCoordIJ(x,y))==0
            fun lose() = distanceMap.get(distanceMap.map.getCoordIJ(x,y))==null
        }

