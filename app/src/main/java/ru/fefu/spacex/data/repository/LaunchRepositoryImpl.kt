package ru.fefu.spacex.data.repository

import ru.fefu.spacex.data.local.dao.FavoriteLaunchDao
import ru.fefu.spacex.data.local.entity.FavoriteLaunchEntity
import ru.fefu.spacex.data.remote.SpaceXApi
import ru.fefu.spacex.data.remote.dto.LaunchDto
import ru.fefu.spacex.data.remote.dto.LaunchQuery
import ru.fefu.spacex.data.remote.dto.QueryOptions
import ru.fefu.spacex.domain.model.Launch
import ru.fefu.spacex.domain.repository.LaunchRepository
import javax.inject.Inject

class LaunchRepositoryImpl @Inject constructor(
    private val api: SpaceXApi,
    private val favoriteDao: FavoriteLaunchDao
) : LaunchRepository {

    override suspend fun getLaunches(): Result<List<Launch>> {
        return try {
            val response = api.queryLaunches(
                LaunchQuery(options = QueryOptions(limit = 20))
            )
            Result.success(response.docs.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getLaunchById(id: String): Result<Launch> {
        return try {
            Result.success(api.getLaunchById(id).toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addFavorite(id: String) {
        favoriteDao.addFavorite(FavoriteLaunchEntity(id))
    }

    override suspend fun removeFavorite(id: String) {
        favoriteDao.removeFavorite(id)
    }

    override suspend fun isFavorite(id: String): Boolean {
        return favoriteDao.isFavorite(id)
    }

    override suspend fun getAllFavoriteIds(): Set<String> {
        return favoriteDao.getFavorites().map { it.launchId }.toSet()
    }

    override suspend fun getFavoriteLaunches(): Result<List<Launch>> {
        val favoriteIds = getAllFavoriteIds()
        if (favoriteIds.isEmpty()) {
            return Result.success(emptyList())
        }
        return getLaunches().mapCatching { launches ->
            launches.filter { it.id in favoriteIds }
        }
    }

    private fun LaunchDto.toDomain() = Launch(
        id = id,
        name = name,
        date = dateUtc,
        success = success
    )
}