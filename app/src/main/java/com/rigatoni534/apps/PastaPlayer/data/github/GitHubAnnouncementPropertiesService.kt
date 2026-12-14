package rigatoni534.apps.PastaPlayer.data.github

import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Properties
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

data class PlayStoreAnnouncementRemoteConfig(
    val enabled: Boolean = false,
    val playStoreUrl: String? = null,
    val title: String? = null,
    val body: String? = null,
    val primaryActionLabel: String? = null,
    val dismissActionLabel: String? = null,
    val linkPendingMessage: String? = null,
)

data class SignOffNoticeRemoteConfig(
    val enabled: Boolean = false,
    val title: String? = null,
    val body: String? = null,
    val downloadUrl: String? = null,
    val downloadActionLabel: String? = null,
    val closeActionLabel: String? = null,
)

@Singleton
class GitHubAnnouncementPropertiesService @Inject constructor() {

    /**
     * Reads announcement flags from a raw properties file in GitHub.
     *
     * Expected keys:
     * - play_store_announcement_enabled
     * - play_store_url
     * - play_store_announcement_title
     * - play_store_announcement_body
     * - play_store_primary_action
     * - play_store_dismiss_action
     * - play_store_link_pending_message
     */
    suspend fun fetchPlayStoreAnnouncement(
        owner: String = "rigatoni534",
        repo: String = "PastaPlayer",
        branch: String = "master",
        configPath: String = "remote-config/app-announcements.properties",
    ): Result<PlayStoreAnnouncementRemoteConfig> {
        return fetchProperties(owner, repo, branch, configPath).map { props ->
            if (props == null) {
                PlayStoreAnnouncementRemoteConfig()
            } else {
                PlayStoreAnnouncementRemoteConfig(
                    enabled = props.booleanFlag("play_store_announcement_enabled"),
                    playStoreUrl = props.stringValue("play_store_url"),
                    title = props.stringValue("play_store_announcement_title"),
                    body = props.stringValue("play_store_announcement_body"),
                    primaryActionLabel = props.stringValue("play_store_primary_action"),
                    dismissActionLabel = props.stringValue("play_store_dismiss_action"),
                    linkPendingMessage = props.stringValue("play_store_link_pending_message"),
                )
            }
        }
    }

    /**
     * Reads the sign-off notice from the same properties file.
     *
     * Expected keys:
     * - sign_off_notice_enabled
     * - sign_off_notice_title
     * - sign_off_notice_body
     * - sign_off_notice_url
     * - sign_off_notice_download_action
     * - sign_off_notice_close_action
     */
    suspend fun fetchSignOffNotice(
        owner: String = "rigatoni534",
        repo: String = "PastaPlayer",
        branch: String = "master",
        configPath: String = "remote-config/app-announcements.properties",
    ): Result<SignOffNoticeRemoteConfig> {
        return fetchProperties(owner, repo, branch, configPath).map { props ->
            if (props == null) {
                SignOffNoticeRemoteConfig()
            } else {
                SignOffNoticeRemoteConfig(
                    enabled = props.booleanFlag("sign_off_notice_enabled"),
                    title = props.stringValue("sign_off_notice_title"),
                    body = props.stringValue("sign_off_notice_body"),
                    downloadUrl = props.stringValue("sign_off_notice_url"),
                    downloadActionLabel = props.stringValue("sign_off_notice_download_action"),
                    closeActionLabel = props.stringValue("sign_off_notice_close_action"),
                )
            }
        }
    }

    /** Returns null when the properties file is not published yet. */
    private suspend fun fetchProperties(
        owner: String,
        repo: String,
        branch: String,
        configPath: String,
    ): Result<Properties?> {
        return withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val rawUrl = "https://raw.githubusercontent.com/$owner/$repo/$branch/$configPath"
                connection = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    addRequestProperty("Accept", "text/plain")
                }

                when (val code = connection.responseCode) {
                    HttpURLConnection.HTTP_OK -> {
                        val response = connection.inputStream.bufferedReader().use { it.readText() }
                        Result.success(Properties().apply { load(StringReader(response)) })
                    }
                    HttpURLConnection.HTTP_NOT_FOUND -> {
                        Timber.i("Remote announcement properties file not found. Keeping announcements disabled.")
                        Result.success(null)
                    }
                    else -> {
                        val errorMessage = connection.errorStream?.bufferedReader()?.use { it.readText() }
                        Result.failure(
                            IllegalStateException("Failed to fetch remote announcement properties: $code - $errorMessage"),
                        )
                    }
                }
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                connection?.disconnect()
            }
        }
    }
}

private fun Properties.stringValue(key: String): String? {
    return getProperty(key)?.trim()?.takeIf { it.isNotEmpty() }
}

private fun Properties.booleanFlag(key: String): Boolean {
    return when (getProperty(key)?.trim()?.lowercase()) {
        "true", "1", "yes", "on" -> true
        else -> false
    }
}
