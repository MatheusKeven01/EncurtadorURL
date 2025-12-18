package com.example.urlshortener
// Bibliotecas
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                TelaPrincipal()
            }
        }
    }
}

@Composable
fun TelaPrincipal() {

    var texto by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(false) }
    var historico by remember { mutableStateOf(listOf<ItemUrl>()) }
    var erro by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        OutlinedTextField(
            value = texto,
            onValueChange = { texto = it },
            label = { Text("Digite a URL") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (texto.isEmpty()) return@Button

                erro = "" // limpar erro anterior


                if (!texto.startsWith("https://") || !texto.contains(".")) {
                    erro = "Digite uma URL válida"
                    return@Button
                }

                scope.launch {
                    carregando = true
                    try {
                        val resposta = ApiService.api.encurtar(
                            RequestUrl(texto)
                        )

                        historico = listOf(
                            ItemUrl(texto, resposta.alias)
                        ) + historico

                        texto = ""
                    } catch (e: Exception) {
                        // Tratamento de erro
                        erro = "Erro ao encurtar a URL"
                    }
                    carregando = false
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Encurtar")
        }

        if (erro.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = erro,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (carregando) {
            CircularProgressIndicator()
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn {
            items(historico) { item ->
                Column {
                    Text("Original: ${item.url}")
                    Text("Alias: ${item.alias}")
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

        //API

interface ApiService {

    @POST("api/alias")
    suspend fun encurtar(
        @Body req: RequestUrl
    ): ResponseUrl

    companion object {
        val api: ApiService =
            Retrofit.Builder()
                .baseUrl("https://url-shortener-server.onrender.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
    }
}

// MODELOS

data class RequestUrl(
    val url: String
)

data class ResponseUrl(
    val alias: String
)

data class ItemUrl(
    val url: String,
    val alias: String
)
