# Pokédex Android

Aplicación móvil desarrollada en Android Studio con Kotlin, Jetpack Compose y Material 3. Permite consultar información de los primeros 151 Pokémon mediante PokéAPI.

## Tecnologías utilizadas

- Kotlin
- Android Studio
- Jetpack Compose
- Material 3
- Retrofit
- Gson
- Coil
- PokéAPI

## Funcionalidades

- Consulta de los primeros 151 Pokémon.
- Visualización de imágenes oficiales.
- Búsqueda de Pokémon por nombre.
- Filtrado por tipo.
- Consulta de detalles, altura, peso y estadísticas.
- Traducción de los tipos al español.
- Actualización manual de datos.
- Almacenamiento temporal de información mediante caché local.

## Arquitectura

El proyecto utiliza una separación por responsabilidades:

- `MainActivity.kt`: interfaz y lógica de presentación.
- `PokemonApi.kt`: conexión con PokéAPI mediante Retrofit.
- `PokemonRepository.kt`: recuperación de datos y gestión de caché.

## API

Los datos se obtienen de [PokéAPI](https://pokeapi.co/).

## Instalación

1. Clonar este repositorio.
2. Abrir el proyecto en Android Studio.
3. Esperar la sincronización de Gradle.
4. Ejecutar la aplicación en un emulador o dispositivo Android.

## Autor

Desarrollado como práctica académica de Interfaces Móviles.
