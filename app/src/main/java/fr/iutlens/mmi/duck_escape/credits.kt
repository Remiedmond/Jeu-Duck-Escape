@file:OptIn(ExperimentalMaterial3Api::class)

package fr.iutlens.mmi.duck_escape

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
    fun CreditsPage(onBack: () -> Unit = {}) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Crédits") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Retour"
                            )
                        }
                    }
                )
            }
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Développement du jeu : Rémi EDMOND, Camille KLUCK")
            Text("UX du jeu : Camille KLUCK, Célestine MAHIEUX ")
            Text("Design du jeu: Célestine MAHIEUX")
            Text("Composition de la musique : Rémi EDMOND")
            Text("Interprétation de la musique : Rémi EDMOND & l'harmonie municipale d'Achicourt")
            Spacer(modifier = Modifier.height(20.dp))
            Text("Un grand merci à tous les contributeurs !")
            Text("Et un grand merci à Mr Dubois pour son aide !")
        }
    }
}
