package com.aetherstream.app.tmdb

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder

@Serializable
data class TmdbListResponse<T>(val results: List<T> = emptyList())

@Serializable
data class TmdbTitle(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    val overview: String? = null,
    @SerialName("media_type") val mediaType: String? = null,
) {
    val displayTitle: String get() = title ?: name ?: "Untitled"
    val displayYear: String get() = (releaseDate ?: firstAirDate).orEmpty().take(4)
    val isTv: Boolean get() = mediaType == "tv" || (title == null && name != null)
}

@Serializable
data class TmdbGenre(val id: Int, val name: String)

@Serializable
data class TmdbCompany(
    val id: Int = 0,
    val name: String = "",
    @SerialName("logo_path") val logoPath: String? = null,
)

@Serializable
data class TmdbImageAsset(
    @SerialName("file_path") val filePath: String = "",
    @SerialName("iso_639_1") val lang: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
)

@Serializable
data class TmdbImagesResponse(
    val logos: List<TmdbImageAsset> = emptyList(),
    val posters: List<TmdbImageAsset> = emptyList(),
)

@Serializable
data class TmdbSeason(
    val id: Int = 0,
    val name: String = "",
    @SerialName("season_number") val seasonNumber: Int = 0,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("air_date") val airDate: String? = null,
)

data class TmdbPosterOption(
    val label: String,
    val posterPath: String,
    val seasonNumber: Int? = null,
)

@Serializable
data class TmdbReleaseDateEntry(val certification: String = "")

@Serializable
data class TmdbReleaseDateCountry(
    @SerialName("iso_3166_1") val country: String = "",
    @SerialName("release_dates") val releaseDates: List<TmdbReleaseDateEntry> = emptyList(),
)

@Serializable
data class TmdbReleaseDatesResponse(val results: List<TmdbReleaseDateCountry> = emptyList())

@Serializable
data class TmdbContentRatingCountry(
    @SerialName("iso_3166_1") val country: String = "",
    val rating: String = "",
)

@Serializable
data class TmdbContentRatingsResponse(val results: List<TmdbContentRatingCountry> = emptyList())

@Serializable
data class TmdbCastMember(
    val id: Int,
    val name: String,
    val character: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
)

@Serializable
data class TmdbCrewMember(val name: String = "", val job: String = "")

@Serializable
data class TmdbCredits(
    val cast: List<TmdbCastMember> = emptyList(),
    val crew: List<TmdbCrewMember> = emptyList(),
)

@Serializable
data class TmdbVideo(val key: String = "", val site: String = "", val type: String = "")

@Serializable
data class TmdbVideosResponse(val results: List<TmdbVideo> = emptyList())

@Serializable
data class TmdbDetailResponse(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    val tagline: String? = null,
    val overview: String? = null,
    val runtime: Int? = null,
    @SerialName("episode_run_time") val episodeRunTime: List<Int> = emptyList(),
    @SerialName("number_of_seasons") val numberOfSeasons: Int? = null,
    val seasons: List<TmdbSeason> = emptyList(),
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("vote_count") val voteCount: Int = 0,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    val genres: List<TmdbGenre> = emptyList(),
    @SerialName("production_companies") val productionCompanies: List<TmdbCompany> = emptyList(),
    val images: TmdbImagesResponse = TmdbImagesResponse(),
    @SerialName("release_dates") val releaseDates: TmdbReleaseDatesResponse? = null,
    @SerialName("content_ratings") val contentRatings: TmdbContentRatingsResponse? = null,
    val credits: TmdbCredits = TmdbCredits(),
    val videos: TmdbVideosResponse = TmdbVideosResponse(),
    val similar: TmdbListResponse<TmdbTitle> = TmdbListResponse(),
) {
    val displayTitle: String get() = title ?: name ?: "Untitled"
    val displayYear: String get() = (releaseDate ?: firstAirDate).orEmpty().take(4)

    val formattedRuntime: String?
        get() {
            val mins = runtime?.takeIf { it > 0 } ?: episodeRunTime.firstOrNull { it > 0 } ?: return null
            val h = mins / 60
            val m = mins % 60
            return if (h > 0) "${h}h ${m}m" else "${m}m"
        }

    val bestLogoPath: String?
        get() = images.logos
            .filter { it.filePath.isNotBlank() }
            .sortedByDescending { (if (it.lang == "en") 100.0 else 0.0) + it.voteAverage }
            .firstOrNull()?.filePath

    val certification: String?
        get() {
            val movieCert = releaseDates?.results
                ?.sortedBy { if (it.country == "US") 0 else if (it.country == "IN") 1 else 2 }
                ?.flatMap { it.releaseDates }
                ?.firstOrNull { it.certification.isNotBlank() }
                ?.certification
            if (!movieCert.isNullOrBlank()) return movieCert
            return contentRatings?.results
                ?.sortedBy { if (it.country == "US") 0 else if (it.country == "IN") 1 else 2 }
                ?.firstOrNull { it.rating.isNotBlank() }
                ?.rating
        }

    val directors: String
        get() = credits.crew.filter { it.job.equals("Director", true) }.map { it.name }.distinct().joinToString(", ")

    val trailerYoutubeKey: String?
        get() = videos.results.firstOrNull { it.site.equals("YouTube", true) && it.type.equals("Trailer", true) }?.key
            ?: videos.results.firstOrNull { it.site.equals("YouTube", true) }?.key
}

@Serializable
data class TmdbPosterDetails(
    @SerialName("poster_path") val posterPath: String? = null,
    val seasons: List<TmdbSeason> = emptyList(),
    val images: TmdbImagesResponse = TmdbImagesResponse(),
)

@Serializable
data class TmdbEpisodeStill(
    @SerialName("episode_number") val episodeNumber: Int = 0,
    val name: String = "",
    @SerialName("still_path") val stillPath: String? = null,
)

@Serializable
data class TmdbSeasonDetailResponse(
    @SerialName("season_number") val seasonNumber: Int = 0,
    @SerialName("poster_path") val posterPath: String? = null,
    val episodes: List<TmdbEpisodeStill> = emptyList(),
)

class TmdbService {
    private val http = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    suspend fun getPopular(apiKey: String, type: String): List<TmdbTitle> = fetchList(
        apiKey,
        "https://api.themoviedb.org/3/$type/popular?api_key=$apiKey",
        type,
    )

    suspend fun getTopRated(apiKey: String, type: String): List<TmdbTitle> = fetchList(
        apiKey,
        "https://api.themoviedb.org/3/$type/top_rated?api_key=$apiKey",
        type,
    )

    suspend fun getUpcoming(apiKey: String): List<TmdbTitle> = fetchList(
        apiKey,
        "https://api.themoviedb.org/3/movie/upcoming?api_key=$apiKey",
        "movie",
    )

    suspend fun getTrending(apiKey: String, type: String): List<TmdbTitle> = fetchList(
        apiKey,
        "https://api.themoviedb.org/3/trending/$type/week?api_key=$apiKey",
        if (type == "all") null else type,
    )

    suspend fun searchMulti(apiKey: String, query: String): List<TmdbTitle> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank() || query.isBlank()) return@withContext emptyList()
        val enc = URLEncoder.encode(query.trim(), "UTF-8")
        val body = fetch("https://api.themoviedb.org/3/search/multi?api_key=$apiKey&query=$enc") ?: return@withContext emptyList()
        runCatching {
            json.decodeFromString<TmdbListResponse<TmdbTitle>>(body).results
                .filter { it.mediaType == "movie" || it.mediaType == "tv" }
        }.getOrDefault(emptyList())
    }

    suspend fun getDetails(apiKey: String, id: Int, isTv: Boolean): TmdbDetailResponse? = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext null
        val seg = if (isTv) "tv" else "movie"
        val url = "https://api.themoviedb.org/3/$seg/$id?api_key=$apiKey&append_to_response=credits,videos,images,release_dates,content_ratings,similar&include_image_language=en,hi,null"
        val body = fetch(url) ?: return@withContext null
        runCatching { json.decodeFromString<TmdbDetailResponse>(body) }.getOrNull()
    }

    suspend fun getPosterOptions(
        apiKey: String,
        id: Int,
        isTv: Boolean,
        fallbackPosterPath: String? = null,
    ): List<TmdbPosterOption> = withContext(Dispatchers.IO) {
        val out = mutableListOf<TmdbPosterOption>()
        val seen = HashSet<String>()
        fun add(label: String, path: String?, seasonNumber: Int? = null) {
            if (!path.isNullOrBlank() && seen.add(path)) {
                out += TmdbPosterOption(label = label, posterPath = path, seasonNumber = seasonNumber)
            }
        }
        val seg = if (isTv) "tv" else "movie"
        val url = "https://api.themoviedb.org/3/$seg/$id?api_key=$apiKey&append_to_response=images&include_image_language=en,hi,null"
        val body = fetch(url)
        val details = body?.let { runCatching { json.decodeFromString<TmdbPosterDetails>(it) }.getOrNull() }
        if (details == null) {
            add("Main", fallbackPosterPath)
            return@withContext out
        }
        add("Main", details.posterPath ?: fallbackPosterPath)
        if (isTv) {
            details.seasons
                .filter { it.seasonNumber > 0 && !it.posterPath.isNullOrBlank() }
                .sortedBy { it.seasonNumber }
                .forEach { s -> add("S${s.seasonNumber}", s.posterPath, s.seasonNumber) }
            details.seasons
                .firstOrNull { it.seasonNumber == 0 && !it.posterPath.isNullOrBlank() }
                ?.let { s -> add("Spec", s.posterPath, 0) }
        }
        var altIdx = 1
        details.images.posters
            .filter { it.filePath.isNotBlank() }
            .sortedByDescending { (if (it.lang == "en" || it.lang == null) 50.0 else 0.0) + it.voteAverage }
            .forEach { img ->
                if (altIdx <= 6 && seen.add(img.filePath)) {
                    out += TmdbPosterOption(label = "Alt $altIdx", posterPath = img.filePath)
                    altIdx++
                }
            }
        out
    }

    private suspend fun fetchList(apiKey: String, url: String, fallbackMediaType: String?): List<TmdbTitle> =
        withContext(Dispatchers.IO) {
            if (apiKey.isBlank()) return@withContext emptyList()
            val body = fetch(url) ?: return@withContext emptyList()
            runCatching {
                json.decodeFromString<TmdbListResponse<TmdbTitle>>(body).results.map { item ->
                    if (item.mediaType == null && fallbackMediaType != null) item.copy(mediaType = fallbackMediaType) else item
                }
            }.getOrDefault(emptyList())
        }

    suspend fun getSeasonDetails(apiKey: String, tvId: Int, seasonNumber: Int): TmdbSeasonDetailResponse? =
        withContext(Dispatchers.IO) {
            if (apiKey.isBlank() || seasonNumber < 0) return@withContext null
            val url = "https://api.themoviedb.org/3/tv/$tvId/season/$seasonNumber?api_key=$apiKey"
            val body = fetch(url) ?: return@withContext null
            runCatching { json.decodeFromString<TmdbSeasonDetailResponse>(body) }.getOrNull()
        }

    private fun fetch(url: String): String? = runCatching {
        val req = Request.Builder().url(url).build()
        http.newCall(req).execute().use { resp -> if (!resp.isSuccessful) null else resp.body?.string() }
    }.getOrNull()
}
