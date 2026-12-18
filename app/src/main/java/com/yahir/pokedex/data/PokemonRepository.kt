
package com.yahir.pokedex.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class PokemonRepository(context: Context) {

    private val preferences = context.getSharedPreferences(
        "pokedex_cache",
        Context.MODE_PRIVATE
    )

    private val gson = Gson()

    private val listType = object : TypeToken<List<PokemonDetail>>() {}.type

    companion object {
        private const val CACHE_KEY = "pokemon_list"
        private const val TIME_KEY = "last_update"
        private const val CACHE_DURATION = 24 * 60 * 60 * 1000L
    }

    suspend fun getPokemonList(forceRefresh: Boolean = false): List<PokemonDetail> {
        val cachedJson = preferences.getString(CACHE_KEY, null)

        val cachedList = cachedJson?.let {
            gson.fromJson<List<PokemonDetail>>(it, listType)
        }

        val lastUpdate = preferences.getLong(TIME_KEY, 0L)
        val isCacheValid = System.currentTimeMillis() - lastUpdate < CACHE_DURATION

        if (!forceRefresh && isCacheValid && !cachedList.isNullOrEmpty()) {
            return cachedList
        }

        return try {
            val response = PokemonApi.service.getPokemonList(limit = 151)

            val result = response.results.chunked(15).flatMap { batch ->
                coroutineScope {
                    batch.map { pokemon ->
                        async {
                            PokemonApi.service.getPokemonDetail(pokemon.name)
                        }
                    }.awaitAll()
                }
            }

            preferences.edit()
                .putString(CACHE_KEY, gson.toJson(result))
                .putLong(TIME_KEY, System.currentTimeMillis())
                .apply()

            result
        } catch (e: Exception) {
            cachedList ?: throw e
        }
    }

    suspend fun refreshPokemonList(): List<PokemonDetail> {
        return getPokemonList(forceRefresh = true)
    }
}
