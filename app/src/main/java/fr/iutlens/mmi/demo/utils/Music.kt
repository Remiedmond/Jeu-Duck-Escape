package fr.iutlens.mmi.demo.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

object Music {
    var mute by mutableStateOf(true)


    private val soundPool = SoundPool.Builder()
        .setMaxStreams(10)
        .setAudioAttributes(
            AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_GAME).build()
        ).build()


    private val soundMap = mutableMapOf<Int,Int>()

    fun loadSound(context: Context, id: Int){
        soundMap.getOrPut(id) { soundPool.load(context,id,1) }
    }
    fun playSound(id: Int,
                  leftVolume: Float = 1f,
                  rightVolume: Float = 1f,
                  priority: Int = 1,
                  loop: Int = 0,
                  rate: Float = 1f
                  ){
        if (mute) return
        soundMap[id]?.let { soundId -> soundPool.play(soundId,leftVolume,rightVolume,priority, loop, rate) }
    }

    @Composable
    operator fun invoke(id: Int){
        val context = LocalContext.current
        val musicPlayer = MediaPlayer.create(context, id)
        musicPlayer.setAudioAttributes(
            AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .setUsage(AudioAttributes.USAGE_GAME).build()
        )

        if (!mute) DisposableEffect(Unit) {
            musicPlayer.isLooping = true
            musicPlayer.start()

            onDispose {
                musicPlayer.stop()
            }
        } else {
            musicPlayer.stop()
        }
    }
}

fun Context.loadSound(id: Int) = Music.loadSound(this, id)