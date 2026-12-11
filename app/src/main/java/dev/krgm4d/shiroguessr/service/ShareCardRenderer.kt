package dev.krgm4d.shiroguessr.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import dev.krgm4d.shiroguessr.R
import dev.krgm4d.shiroguessr.model.GameRound
import dev.krgm4d.shiroguessr.model.GameState
import dev.krgm4d.shiroguessr.ui.theme.AccentPrimary
import dev.krgm4d.shiroguessr.ui.theme.CanvasDeep
import dev.krgm4d.shiroguessr.ui.theme.CanvasElevated
import dev.krgm4d.shiroguessr.ui.theme.SampleBorder
import dev.krgm4d.shiroguessr.ui.theme.TextPrimary
import dev.krgm4d.shiroguessr.ui.theme.TextSecondary

/**
 * Renders the result card shared alongside the share text: total score,
 * the five round colors, and the Play Store link.
 *
 * The layout matches the iOS version's `ShareCardView.swift`.
 */
object ShareCardRenderer {

    const val WIDTH = 1200
    const val HEIGHT = 630
    const val STORE_URL = "https://play.google.com/store/apps/details?id=dev.krgm4d.shiroguessr"

    private const val PADDING_X = 64f
    private const val SWATCH_TOP = 318f
    private const val SWATCH_HEIGHT = 150f
    private const val SWATCH_GAP = 24f
    private const val SWATCH_RADIUS = 16f

    fun render(context: Context, gameState: GameState): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val mono = ResourcesCompat.getFont(context, R.font.jetbrains_mono_regular)
        val serif = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val shareService = ShareService()

        canvas.drawColor(CanvasDeep.toArgb())

        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textSize = 44f
        paint.color = AccentPrimary.toArgb()
        canvas.drawText("白Guessr", PADDING_X, 92f, paint)

        val score = shareService.formatScore(gameState.totalScore)
        paint.typeface = serif
        paint.textSize = 128f
        paint.color = TextPrimary.toArgb()
        canvas.drawText(score, PADDING_X, 240f, paint)
        val scoreWidth = paint.measureText(score)
        paint.textSize = 44f
        paint.color = TextSecondary.toArgb()
        canvas.drawText("/ 5,000", PADDING_X + scoreWidth + 20f, 240f, paint)

        val rounds = gameState.rounds
        val swatchWidth =
            (WIDTH - PADDING_X * 2 - SWATCH_GAP * (rounds.size - 1)) / rounds.size
        paint.typeface = mono
        paint.textSize = 28f
        paint.textAlign = Paint.Align.CENTER
        rounds.forEachIndexed { index, round ->
            val left = PADDING_X + index * (swatchWidth + SWATCH_GAP)
            val rect = RectF(left, SWATCH_TOP, left + swatchWidth, SWATCH_TOP + SWATCH_HEIGHT)
            drawSwatch(canvas, paint, rect, round)
            paint.style = Paint.Style.FILL
            paint.color = AccentPrimary.toArgb()
            canvas.drawText(
                shareService.formatScore(round.score ?: 0),
                rect.centerX(),
                rect.bottom + 40f,
                paint,
            )
        }

        paint.textAlign = Paint.Align.LEFT
        paint.textSize = 24f
        paint.color = TextSecondary.toArgb()
        canvas.drawText(STORE_URL, PADDING_X, 578f, paint)

        return bitmap
    }

    /**
     * Target (left half) and guess (right half) share one swatch so the
     * seam between them shows how close the guess was.
     */
    private fun drawSwatch(canvas: Canvas, paint: Paint, rect: RectF, round: GameRound) {
        val outline = Path().apply {
            addRoundRect(rect, SWATCH_RADIUS, SWATCH_RADIUS, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(outline)
        paint.style = Paint.Style.FILL
        // Target fills the whole swatch so the anti-aliased seam never shows the background
        paint.color = round.targetColor.toComposeColor().toArgb()
        canvas.drawRect(rect, paint)
        paint.color = (round.selectedColor?.toComposeColor() ?: CanvasElevated).toArgb()
        canvas.drawRect(rect.centerX(), rect.top, rect.right, rect.bottom, paint)
        canvas.restore()

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = SampleBorder.toArgb()
        canvas.drawPath(outline, paint)
    }
}
