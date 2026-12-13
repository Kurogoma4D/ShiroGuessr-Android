package dev.krgm4d.shiroguessr.service

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.android.play.core.review.ReviewManagerFactory
import dev.krgm4d.shiroguessr.BuildConfig

/**
 * Decides when to ask for a Play Store review and launches the
 * Play In-App Review flow.
 *
 * A review is requested for a total score of [SCORE_THRESHOLD] or more,
 * at most once per app version. Corresponds to the iOS version's
 * ReviewPromptService.swift.
 */
class ReviewPromptManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun shouldRequestReview(totalScore: Int): Boolean = shouldRequestReview(
        totalScore = totalScore,
        versionName = BuildConfig.VERSION_NAME,
        lastRequestedVersion = prefs.getString(KEY_LAST_REQUESTED_VERSION, null),
    )

    /**
     * Launches the In-App Review flow and records the current version.
     *
     * The version is recorded only after Play returns a review flow, so a
     * failed request (e.g. Play Store unavailable) is retried on a later game.
     */
    fun requestReview(activity: Activity) {
        val manager = ReviewManagerFactory.create(activity)
        manager.requestReviewFlow().addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "Review flow unavailable", task.exception)
                return@addOnCompleteListener
            }
            prefs.edit().putString(KEY_LAST_REQUESTED_VERSION, BuildConfig.VERSION_NAME).apply()
            manager.launchReviewFlow(activity, task.result)
        }
    }

    companion object {
        const val SCORE_THRESHOLD = 4000

        private const val TAG = "ReviewPromptManager"
        private const val PREFS_NAME = "shiroguessr_review_prompt"
        private const val KEY_LAST_REQUESTED_VERSION = "last_requested_version"

        internal fun shouldRequestReview(
            totalScore: Int,
            versionName: String,
            lastRequestedVersion: String?,
        ): Boolean = totalScore >= SCORE_THRESHOLD && lastRequestedVersion != versionName
    }
}
