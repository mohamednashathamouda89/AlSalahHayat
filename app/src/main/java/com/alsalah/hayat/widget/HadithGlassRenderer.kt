package com.alsalah.hayat.widget

import android.content.Context
import android.graphics.*
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.alsalah.hayat.data.model.*
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Procedural Liquid Glass + Islamic Rosette renderer.
 * Produces identical pixel-crisp bitmaps for BOTH the live Compose editor
 * preview and actual RemoteViews Home Screen / OneUI Lock Screen widgets.
 */
object HadithGlassRenderer {
    private val typefaceCache = mutableMapOf<String, Typeface>()

    fun loadTypeface(context: Context?, choice: ArabicFontChoice): Typeface {
        typefaceCache[choice.key]?.let { return it }
        val file = choice.assetFile
        if (context != null && file != null) {
            try {
                val tf = Typeface.createFromAsset(context.assets, "fonts/$file")
                typefaceCache[choice.key] = tf
                return tf
            } catch (_: Exception) {
                // Gracefully fall back to system typeface if font asset missing
            }
        }
        val base = if (choice.fallbackSerif) Typeface.SERIF else Typeface.DEFAULT
        val style = if (choice.fallbackBold) Typeface.BOLD else Typeface.NORMAL
        return Typeface.create(base, style).also { typefaceCache[choice.key] = it }
    }

    fun renderWidgetBitmap(
        hadith: Hadith,
        config: WidgetDesignConfig,
        widthPx: Int = 920,
        heightPx: Int = 620,
        includePreviewBackdrop: Boolean = false,
        compactLockMode: Boolean = false,
        context: Context? = null
    ): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val outerRect = RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat())
        if (includePreviewBackdrop) {
            drawPreviewWallpaper(canvas, outerRect)
        }

        val padPx = if (config.advancedEnabled) {
            val basePad = (config.paddingPercent.coerceIn(0, 25) / 100f) * min(widthPx, heightPx) * 0.6f
            if (includePreviewBackdrop) basePad + min(widthPx, heightPx) * 0.08f else basePad
        } else {
            if (includePreviewBackdrop) min(widthPx, heightPx) * 0.08f else 0f
        }

        val cardRect = RectF(
            outerRect.left + padPx,
            outerRect.top + padPx,
            outerRect.right - padPx,
            outerRect.bottom - padPx
        )

        val maxRadius = min(cardRect.width(), cardRect.height()) * 0.24f
        val cornerRadius = when {
            !config.advancedEnabled -> maxRadius * 0.65f
            config.shape == WidgetShape.SQUARE -> maxRadius * 0.12f
            config.shape == WidgetShape.SQUIRCLE -> (config.cornersPercent / 100f) * maxRadius * 0.72f
            else -> (config.cornersPercent / 100f) * maxRadius
        }

        val cardPath = Path().apply {
            addRoundRect(cardRect, cornerRadius, cornerRadius, Path.Direction.CW)
        }

        canvas.save()
        canvas.clipPath(cardPath)

        // 1. Background fill
        if (config.bgEnabled) {
            drawBackgroundFill(canvas, cardRect, config, includePreviewBackdrop)
        }

        // 2. Subtle inner frosted sheen for Liquid Glass depth
        if (config.glassEnabled && config.bgEnabled) {
            val sheenAlpha = ((config.glassOpacity / 100f) * when (config.liquidMode) {
                LiquidGlassMode.LIQUID -> 52f
                LiquidGlassMode.FROSTED -> 36f
                LiquidGlassMode.MINIMAL -> 18f
            }).toInt().coerceIn(0, 120)

            val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    cardRect.left, cardRect.top,
                    cardRect.right, cardRect.bottom,
                    intArrayOf(
                        Color.argb(sheenAlpha, 255, 255, 255),
                        Color.argb((sheenAlpha * 0.25f).toInt(), 255, 255, 255),
                        Color.argb(0, 255, 255, 255),
                        Color.argb((sheenAlpha * 0.35f).toInt(), 180, 210, 255)
                    ),
                    floatArrayOf(0f, 0.38f, 0.65f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(cardRect, sheenPaint)
        }

        // 3. Corner Islamic Rosette / Mandala Ornament
        if (config.ornamentEnabled && !compactLockMode) {
            val ornRadius = min(cardRect.width(), cardRect.height()) * 0.42f
            val ornAlpha = ((config.ornamentOpacity.coerceIn(0, 100) / 100f) * 255f).toInt().coerceIn(0, 255)
            drawRosette(
                canvas = canvas,
                cx = cardRect.left + ornRadius * 0.36f,
                cy = cardRect.top + ornRadius * 0.28f,
                radius = ornRadius,
                styleIndex = config.ornamentStyle,
                color = withAlpha(Color.WHITE, ornAlpha)
            )
        }

        // 4. Arabic Hadith Text & optional Source
        drawHadithText(canvas, cardRect, hadith, config, compactLockMode, context)

        canvas.restore()

        // 5. Liquid Glass Specular Rim Border
        if (config.glassEnabled) {
            val strokePx = (1.5f + (config.highlightThickness.coerceIn(0, 100) / 100f) * 5.0f) *
                (widthPx / 920f).coerceAtLeast(0.7f)
            val baseAlpha = ((config.highlightStrength.coerceIn(0, 100) / 100f) *
                (config.glassOpacity.coerceIn(0, 100) / 100f) * 220f).toInt().coerceIn(0, 235)
            val hl = config.highlightColor

            val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = strokePx
                shader = LinearGradient(
                    cardRect.left, cardRect.top,
                    cardRect.right, cardRect.bottom,
                    intArrayOf(
                        withAlpha(hl, baseAlpha),
                        withAlpha(hl, (baseAlpha * 0.28f).toInt()),
                        withAlpha(hl, (baseAlpha * 0.14f).toInt()),
                        withAlpha(hl, (baseAlpha * 0.72f).toInt())
                    ),
                    floatArrayOf(0f, 0.35f, 0.7f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            val insetRect = RectF(
                cardRect.left + strokePx / 2f,
                cardRect.top + strokePx / 2f,
                cardRect.right - strokePx / 2f,
                cardRect.bottom - strokePx / 2f
            )
            canvas.drawRoundRect(insetRect, cornerRadius, cornerRadius, rimPaint)
        }

        return bmp
    }

    private fun drawPreviewWallpaper(canvas: Canvas, rect: RectF) {
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(
                    Color.parseColor("#3D24A8"),
                    Color.parseColor("#1D39C4"),
                    Color.parseColor("#0B2A8F"),
                    Color.parseColor("#071C5C")
                ),
                floatArrayOf(0f, 0.32f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, rect.width() * 0.06f, rect.width() * 0.06f, bg)

        // Subtle diagonal silky ribbons like Samsung/abstract blue wallpaper
        val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        for (i in 0..4) {
            val offset = i * rect.width() * 0.24f
            val path = Path().apply {
                moveTo(offset - rect.width() * 0.15f, rect.top)
                lineTo(offset + rect.width() * 0.08f, rect.top)
                lineTo(offset + rect.width() * 0.42f, rect.bottom)
                lineTo(offset + rect.width() * 0.18f, rect.bottom)
                close()
            }
            ribbonPaint.shader = LinearGradient(
                offset, rect.top, offset + rect.width() * 0.25f, rect.bottom,
                intArrayOf(
                    Color.argb(45 - i * 5, 110, 145, 255),
                    Color.argb(12, 10, 30, 120)
                ),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(path, ribbonPaint)
        }
    }

    private fun drawBackgroundFill(
        canvas: Canvas,
        rect: RectF,
        config: WidgetDesignConfig,
        includePreviewBackdrop: Boolean
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val opacityFrac = config.blurOpacity.coerceIn(0, 100) / 100f

        when (config.fillMode) {
            WidgetFillMode.BLUR -> {
                val baseAlpha = (28 + (opacityFrac * 140f)).toInt().coerceIn(20, 185)
                val tint = config.bgColor
                paint.shader = LinearGradient(
                    rect.left, rect.top, rect.left, rect.bottom,
                    intArrayOf(
                        withAlpha(tint, (baseAlpha * 1.25f).toInt().coerceAtMost(210)),
                        withAlpha(tint, (baseAlpha * 0.65f).toInt().coerceAtLeast(18)),
                        withAlpha(if (includePreviewBackdrop) Color.parseColor("#1D3FA6") else Color.BLACK, (baseAlpha * 0.55f).toInt().coerceAtLeast(18))
                    ),
                    floatArrayOf(0f, 0.52f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            WidgetFillMode.COLOR -> {
                val alpha = (90 + opacityFrac * 165f).toInt().coerceIn(60, 255)
                paint.color = withAlpha(config.bgColor, alpha)
            }
            WidgetFillMode.GRADIENT -> {
                paint.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(config.gradientStart, config.gradientEnd),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            WidgetFillMode.THEME -> {
                paint.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(Color.parseColor("#0D3B32"), Color.parseColor("#06191B")),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            WidgetFillMode.PHOTO -> {
                paint.shader = LinearGradient(
                    rect.left, rect.top, rect.left, rect.bottom,
                    intArrayOf(Color.parseColor("#102247"), Color.parseColor("#1C1542"), Color.parseColor("#0A1328")),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
        }
        canvas.drawRect(rect, paint)
    }

    private fun drawHadithText(
        canvas: Canvas,
        cardRect: RectF,
        hadith: Hadith,
        config: WidgetDesignConfig,
        compactLockMode: Boolean,
        context: Context?
    ) {
        val noBg = !config.bgEnabled
        val textPadH = cardRect.width() * (if (noBg) 0.03f else 0.06f)
        val textPadV = cardRect.height() * (if (noBg) 0.03f else if (compactLockMode) 0.055f else 0.06f)
        val availWidth = (cardRect.width() - textPadH * 2f).toInt().coerceAtLeast(60)
        // Reserve a small bottom band for the source line if enabled so text fills cleanly without overlap
        val sourceReserve = if (config.showSource) cardRect.height() * 0.16f else 0f
        val availHeight = (cardRect.height() - textPadV * 2f - sourceReserve).coerceAtLeast(32f)

        val isLightSolid = config.fillMode == WidgetFillMode.COLOR &&
            Color.luminance(config.bgColor) > 0.65f && config.blurOpacity > 40

        val mainColor = if (isLightSolid) Color.parseColor("#0F1B1D") else Color.WHITE
        val srcColor = if (isLightSolid) Color.parseColor("#35504E") else Color.argb(230, 238, 244, 255)

        val tf = loadTypeface(context, config.fontChoice)
        val scaleFactor = config.fontSizePercent.coerceIn(30, 200) / 100f

        val isTallScript = config.fontChoice in setOf(
            ArabicFontChoice.LATEEF,
            ArabicFontChoice.AMIRI,
            ArabicFontChoice.AMIRI_BOLD,
            ArabicFontChoice.SCHEHERAZADE,
            ArabicFontChoice.MIRZA,
            ArabicFontChoice.AREF_RUQAA
        )

        val rawText = hadith.text.trim()
        val displayBody = if (config.showProphetPrefix && !rawText.contains("رسول الله") && !rawText.contains("رَسُولُ اللَّهِ")) {
            "قَالَ رَسُولُ اللَّهِ ﷺ $rawText"
        } else {
            rawText
        }

        val align = when (config.textHAlign) {
            TextHAlign.CENTER -> Layout.Alignment.ALIGN_CENTER
            TextHAlign.START -> Layout.Alignment.ALIGN_NORMAL   // يمين (Right edge in RTL)
            TextHAlign.END -> Layout.Alignment.ALIGN_OPPOSITE   // يسار (Left edge in RTL)
        }

        val sourceText = if (config.showSource) "– ${hadith.source} –" else ""

        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mainColor
            typeface = tf
            // Stronger crisp dark shadow when transparent so text pops even over bright sky wallpapers
            setShadowLayer(
                if (noBg) 10f else 6f,
                0f,
                if (noBg) 2.5f else 1.8f,
                Color.argb(if (noBg) 200 else 135, 0, 0, 0)
            )
        }
        val srcPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = srcColor
            typeface = tf
            setShadowLayer(
                if (noBg) 8f else 4f,
                0f,
                2f,
                Color.argb(if (noBg) 190 else 115, 0, 0, 0)
            )
        }

        val lineSpacingMult = if (isTallScript) 0.94f else 1.06f

        fun buildLayout(size: Float): StaticLayout {
            textPaint.textSize = size
            return StaticLayout.Builder
                .obtain(displayBody, 0, displayBody.length, textPaint, availWidth)
                .setTextDirection(android.text.TextDirectionHeuristics.RTL)
                .setAlignment(align)
                .setLineSpacing(0f, lineSpacingMult)
                .setIncludePad(false)
                .build()
        }

        // Binary search the exact optimal font size that fills the widget box cleanly (100% = optimal fill!)
        val targetFillHeight = availHeight * 0.88f
        var lo = 10f
        var hi = (min(availWidth.toFloat(), availHeight) * 0.62f).coerceAtLeast(18f).coerceAtMost(150f)
        repeat(10) {
            val mid = (lo + hi) / 2f
            val l = buildLayout(mid)
            if (l.height <= targetFillHeight) {
                lo = mid
            } else {
                hi = mid
            }
        }

        // Apply user's fine-tuning multiplier (100% = exact optimal fill for this widget size)
        var fontSize = (lo * scaleFactor).coerceIn(10f, 150f)
        var mainLayout = buildLayout(fontSize)
        val hardMaxHeight = (cardRect.height() - textPadV * 2f).coerceAtLeast(32f)
        while (mainLayout.height > hardMaxHeight && fontSize > 10f) {
            fontSize -= 2f
            mainLayout = buildLayout(fontSize)
        }

        // Vertical alignment clamped strictly inside safe bounds
        val safeTop = cardRect.top + textPadV
        val safeBottom = cardRect.bottom - textPadV - (if (config.showSource) sourceReserve * 0.65f else 0f)
        val rawStartY = when (config.textVAlign) {
            TextVAlign.TOP -> safeTop
            TextVAlign.BOTTOM -> safeBottom - mainLayout.height
            TextVAlign.CENTER -> (safeTop + safeBottom) / 2f - mainLayout.height / 2f
        }
        val startY = rawStartY.coerceIn(safeTop, (cardRect.bottom - textPadV - mainLayout.height).coerceAtLeast(safeTop))

        canvas.save()
        canvas.translate(cardRect.left + textPadH, startY)
        mainLayout.draw(canvas)
        canvas.restore()

        // Draw Source independently at exact user-chosen (sourcePosX%, sourcePosY%) coordinates
        if (sourceText.isNotEmpty()) {
            val srcSize = (fontSize * 0.56f).coerceIn(12f, 44f)
            srcPaint.textSize = srcSize
            val srcWidth = srcPaint.measureText(sourceText)
            val fm = srcPaint.fontMetrics

            val minX = cardRect.left + cardRect.width() * 0.03f
            val maxX = (cardRect.right - cardRect.width() * 0.03f - srcWidth).coerceAtLeast(minX)
            val srcX = minX + (maxX - minX) * (config.sourcePosX.coerceIn(0, 100) / 100f)

            val minY = cardRect.top + cardRect.height() * 0.03f - fm.ascent
            val maxY = (cardRect.bottom - cardRect.height() * 0.03f - fm.descent).coerceAtLeast(minY)
            val srcBaselineY = minY + (maxY - minY) * (config.sourcePosY.coerceIn(0, 100) / 100f)

            srcPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(sourceText, srcX, srcBaselineY, srcPaint)
        }
    }

    /**
     * Generates small standalone rosette thumbnail bitmaps for the Customize picker row.
     */
    fun renderOrnamentThumbnail(styleIndex: Int, sizePx: Int = 140): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawRosette(
            canvas = canvas,
            cx = sizePx * 0.24f,
            cy = sizePx * 0.24f,
            radius = sizePx * 0.68f,
            styleIndex = styleIndex,
            color = Color.argb(230, 235, 240, 255)
        )
        return bmp
    }

    /**
     * Draws 5 distinct original procedural Islamic geometric rosettes/mandalas.
     */
    private fun drawRosette(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        styleIndex: Int,
        color: Int
    ) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = (radius * 0.026f).coerceAtLeast(1.8f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = withAlpha(color, (Color.alpha(color) * 0.42f).toInt())
            style = Paint.Style.FILL
        }

        val petals = when (styleIndex % 5) {
            0 -> 8
            1 -> 12
            2 -> 8
            3 -> 10
            else -> 16
        }

        when (styleIndex % 5) {
            0 -> {
                // Classic 8-point interlocking star rings
                val p1 = Path()
                val p2 = Path()
                for (i in 0 until petals * 2) {
                    val ang = Math.toRadians(i * (360.0 / (petals * 2)))
                    val r = if (i % 2 == 0) radius * 0.92f else radius * 0.56f
                    val x = cx + (r * cos(ang)).toFloat()
                    val y = cy + (r * sin(ang)).toFloat()
                    if (i == 0) p1.moveTo(x, y) else p1.lineTo(x, y)
                }
                p1.close()
                canvas.drawPath(p1, stroke)
                stroke.strokeWidth *= 0.8f
                for (i in 0 until petals) {
                    val ang = Math.toRadians(i * (360.0 / petals))
                    val x = cx + (radius * 0.42f * cos(ang)).toFloat()
                    val y = cy + (radius * 0.42f * sin(ang)).toFloat()
                    p2.addCircle(x, y, radius * 0.22f, Path.Direction.CW)
                }
                canvas.drawPath(p2, stroke)
                canvas.drawCircle(cx, cy, radius * 0.16f, fill)
            }
            1 -> {
                // Scalloped 12-petal floral mandala
                for (i in 0 until petals) {
                    canvas.save()
                    canvas.rotate(i * (360f / petals), cx, cy)
                    val leaf = Path().apply {
                        moveTo(cx, cy - radius * 0.26f)
                        quadTo(cx + radius * 0.20f, cy - radius * 0.62f, cx, cy - radius * 0.92f)
                        quadTo(cx - radius * 0.20f, cy - radius * 0.62f, cx, cy - radius * 0.26f)
                        close()
                    }
                    canvas.drawPath(leaf, fill)
                    canvas.drawPath(leaf, stroke)
                    canvas.restore()
                }
                canvas.drawCircle(cx, cy, radius * 0.26f, stroke)
                canvas.drawCircle(cx, cy, radius * 0.10f, fill)
            }
            2 -> {
                // Layered Islamic lotus rosette (featured default)
                for (layer in listOf(0.95f, 0.72f, 0.48f)) {
                    for (i in 0 until petals) {
                        canvas.save()
                        val offsetDeg = if (layer == 0.72f) 22.5f else 0f
                        canvas.rotate(i * (360f / petals) + offsetDeg, cx, cy)
                        val petal = Path().apply {
                            moveTo(cx, cy - radius * layer * 0.2f)
                            cubicTo(
                                cx + radius * layer * 0.36f, cy - radius * layer * 0.45f,
                                cx + radius * layer * 0.28f, cy - radius * layer * 0.85f,
                                cx, cy - radius * layer
                            )
                            cubicTo(
                                cx - radius * layer * 0.28f, cy - radius * layer * 0.85f,
                                cx - radius * layer * 0.36f, cy - radius * layer * 0.45f,
                                cx, cy - radius * layer * 0.2f
                            )
                            close()
                        }
                        canvas.drawPath(petal, stroke)
                        if (layer == 0.48f) canvas.drawPath(petal, fill)
                        canvas.restore()
                    }
                }
                canvas.drawCircle(cx, cy, radius * 0.14f, stroke)
            }
            3 -> {
                // Botanical 10-branch filigree
                for (i in 0 until petals) {
                    canvas.save()
                    canvas.rotate(i * (360f / petals), cx, cy)
                    canvas.drawLine(cx, cy - radius * 0.18f, cx, cy - radius * 0.90f, stroke)
                    canvas.drawOval(
                        RectF(cx - radius * 0.12f, cy - radius * 0.78f, cx + radius * 0.12f, cy - radius * 0.46f),
                        fill
                    )
                    canvas.drawOval(
                        RectF(cx - radius * 0.08f, cy - radius * 0.96f, cx + radius * 0.08f, cy - radius * 0.74f),
                        stroke
                    )
                    canvas.restore()
                }
                canvas.drawCircle(cx, cy, radius * 0.18f, stroke)
            }
            else -> {
                // Sunburst 16-ray medallion
                val star = Path()
                for (i in 0 until petals * 2) {
                    val ang = Math.toRadians(i * (360.0 / (petals * 2)))
                    val r = if (i % 2 == 0) radius * 0.94f else radius * 0.62f
                    val x = cx + (r * cos(ang)).toFloat()
                    val y = cy + (r * sin(ang)).toFloat()
                    if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
                }
                star.close()
                canvas.drawPath(star, fill)
                canvas.drawPath(star, stroke)
                canvas.drawCircle(cx, cy, radius * 0.42f, stroke)
                canvas.drawCircle(cx, cy, radius * 0.22f, fill)
            }
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
