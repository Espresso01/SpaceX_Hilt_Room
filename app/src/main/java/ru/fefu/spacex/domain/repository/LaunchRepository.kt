package ru.fefu.spacex.domain.repository

import ru.fefu.spacex.domain.model.Launch

interface LaunchRepository {
    suspend fun getLaunches(): Result<List<Launch>>
    suspend fun getLaunchById(id: String): Result<Launch>
    suspend fun addFavorite(id: String)
    suspend fun removeFavorite(id: String)
    suspend fun isFavorite(id: String): Boolean
}