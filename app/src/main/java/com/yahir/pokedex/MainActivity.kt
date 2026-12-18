
package com.yahir.pokedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.yahir.pokedex.data.PokemonDetail
import com.yahir.pokedex.data.PokemonRepository
import com.yahir.pokedex.ui.theme.PokedexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PokedexTheme {
                PokedexScreen()
            }
        }
    }
}

fun traducirTipo(tipo: String): String {
    return when (tipo.lowercase()) {
        "grass" -> "Planta"
        "poison" -> "Veneno"
        "fire" -> "Fuego"
        "water" -> "Agua"
        "electric" -> "Eléctrico"
        "bug" -> "Bicho"
        "dragon" -> "Dragón"
        "fairy" -> "Hada"
        "ghost" -> "Fantasma"
        "ground" -> "Tierra"
        "rock" -> "Roca"
        "psychic" -> "Psíquico"
        "ice" -> "Hielo"
        "fighting" -> "Lucha"
        "flying" -> "Volador"
        "normal" -> "Normal"
        "dark" -> "Siniestro"
        "steel" -> "Acero"
        else -> tipo.replaceFirstChar { it.uppercase() }
    }
}

@Composable
fun PokedexScreen() {
    val context = LocalContext.current

    val repository = remember {
        PokemonRepository(context.applicationContext)
    }

    var pokemonList by remember {
        mutableStateOf<List<PokemonDetail>>(emptyList())
    }

    var search by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("Todos") }
    var selectedPokemon by remember {
        mutableStateOf<PokemonDetail?>(null)
    }

    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }

    LaunchedEffect(reload) {
        loading = true
        error = null

        try {
            pokemonList = if (reload == 0) {
                repository.getPokemonList()
            } else {
                repository.refreshPokemonList()
            }
        } catch (e: Exception) {
            error = e.message ?: "No se pudieron cargar los Pokémon"
        }

        loading = false
    }

    val types = listOf("Todos") + pokemonList
        .flatMap { pokemon ->
            pokemon.types.map { it.type.name }
        }
        .distinct()
        .sorted()

    val filteredPokemon = pokemonList.filter { pokemon ->
        val matchesName = pokemon.name.contains(
            search,
            ignoreCase = true
        )

        val matchesType = selectedType == "Todos" ||
                pokemon.types.any {
                    it.type.name == selectedType
                }

        matchesName && matchesType
    }

    Scaffold(
        containerColor = Color(0xFFF5F6FA)
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp)
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "POKÉDEX",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFE53935)
            )

            Text(
                text = "Explora el mundo Pokémon",
                fontSize = 15.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Buscar Pokémon...")
                },
                leadingIcon = {
                    Text("🔎")
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Filtrar por tipo",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                types.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = {
                            selectedType = type
                        },
                        label = {
                            Text(
                                if (type == "Todos") {
                                    "Todos"
                                } else {
                                    traducirTipo(type)
                                }
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pokémon",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${filteredPokemon.size} encontrados",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        reload++
                    },
                    enabled = !loading
                ) {
                    Text("↻ Actualizar datos")
                }
            }

            when {
                loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Text("Cargando Pokémon...")
                        }
                    }
                }

                error != null && pokemonList.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = error ?: "Error desconocido",
                            color = Color.Red
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Button(
                            onClick = {
                                reload++
                            }
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(
                            items = filteredPokemon,
                            key = { it.id }
                        ) { pokemon ->

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedPokemon = pokemon
                                    },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 3.dp
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${pokemon.id}.png",
                                        contentDescription = pokemon.name,
                                        modifier = Modifier
                                            .size(95.dp)
                                            .background(
                                                Color(0xFFF1F3F8),
                                                RoundedCornerShape(18.dp)
                                            ),
                                        contentScale = ContentScale.Fit
                                    )

                                    Spacer(
                                        modifier = Modifier.width(14.dp)
                                    )

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "#${pokemon.id.toString().padStart(3, '0')}",
                                            color = Color.Gray,
                                            fontSize = 12.sp
                                        )

                                        Text(
                                            text = pokemon.name.replaceFirstChar {
                                                it.uppercase()
                                            },
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Spacer(
                                            modifier = Modifier.height(6.dp)
                                        )

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            pokemon.types.forEach { slot ->
                                                Surface(
                                                    color = Color(0xFFE3F2FD),
                                                    shape = RoundedCornerShape(20.dp)
                                                ) {
                                                    Text(
                                                        text = traducirTipo(
                                                            slot.type.name
                                                        ),
                                                        modifier = Modifier.padding(
                                                            horizontal = 9.dp,
                                                            vertical = 5.dp
                                                        ),
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Text(
                                        text = "›",
                                        fontSize = 28.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }

                        if (filteredPokemon.isEmpty()) {
                            item {
                                Text(
                                    text = "No se encontraron Pokémon.",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedPokemon?.let { pokemon ->
        AlertDialog(
            onDismissRequest = {
                selectedPokemon = null
            },
            title = {
                Text(
                    text = pokemon.name.replaceFirstChar {
                        it.uppercase()
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${pokemon.id}.png",
                        contentDescription = pokemon.name,
                        modifier = Modifier.size(160.dp),
                        contentScale = ContentScale.Fit
                    )

                    Text("Número: #${pokemon.id}")
                    Text("Altura: ${pokemon.height / 10.0} m")
                    Text("Peso: ${pokemon.weight / 10.0} kg")

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "Tipos",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    pokemon.types.forEach { slot ->
                        Text(traducirTipo(slot.type.name))
                    }

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "Estadísticas",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    pokemon.stats.forEach { stat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stat.stat.name
                                    .replace("-", " ")
                                    .replaceFirstChar {
                                        it.uppercase()
                                    }
                            )

                            Text(
                                text = stat.base_stat.toString(),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedPokemon = null
                    }
                ) {
                    Text("Cerrar")
                }
            }
        )
    }
}
