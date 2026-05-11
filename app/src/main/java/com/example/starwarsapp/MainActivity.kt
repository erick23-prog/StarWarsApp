package com.example.starwarsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.starwarsapp.ui.theme.StarWarsAppTheme
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// Modelos para la API
data class SwapiResponse(val results: List<CharacterResult>)
data class CharacterResult(val name: String)

// Servicio API
interface SwapiService {
    @GET("people/")
    suspend fun getCharacters(): SwapiResponse
}

// Retrofit
object RetrofitInstance {
    private const val BASE_URL = "https://swapi.dev/api/"
    val api: SwapiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SwapiService::class.java)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StarWarsAppTheme {
                StarWarsApp()
            }
        }
    }
}

@Composable
fun StarWarsApp() {
    var isLoading by remember { mutableStateOf(true) }
    var personajes by remember { mutableStateOf(listOf<CharacterResult>()) }

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitInstance.api.getCharacters()
            personajes = response.results
            isLoading = false
        } catch (e: Exception) {
            personajes = listOf(
                CharacterResult("Error de conexión"),
                CharacterResult("Verifica tu internet")
            )
            isLoading = false
        }
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Color.Yellow, strokeWidth = 4.dp, modifier = Modifier.size(60.dp))
                Text("CARGANDO...", color = Color.Yellow, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 20.dp))
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header (mismo diseño)
            Box(modifier = Modifier.fillMaxWidth().height(100.dp).background(Color(0xFF1a1a2e)), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⚔️ STAR WARS ⚔️", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Yellow, letterSpacing = 3.sp)
                    Text("Personajes de la Galaxia", fontSize = 12.sp, color = Color.White)
                }
            }
            // Lista (mismo diseño que el código 2)
            LazyColumn {
                items(personajes) { personaje ->
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1a1a2e)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            // Imagen con Coil (reemplaza el ícono)
                            AsyncImage(
                                model = "https://upload.wikimedia.org/wikipedia/commons/thumb/6/6c/Star_Wars_Logo.svg/1200px-Star_Wars_Logo.svg.png",
                                contentDescription = personaje.name,
                                modifier = Modifier.size(60.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                                Text(personaje.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Yellow)
                                Text("Jedi / Sith", fontSize = 13.sp, color = Color.White)
                                Text("Galaxia", fontSize = 12.sp, color = Color.Gray)
                            }
                            Text("⚔️", fontSize = 28.sp)
                        }
                    }
                }
            }
        }
    }
}