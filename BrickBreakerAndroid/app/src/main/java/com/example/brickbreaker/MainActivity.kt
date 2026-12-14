package com.example.brickbreaker

import android.app.Activity
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.graphics.*
import android.content.Context
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        setContentView(GameView(this))
    }
}

private class GameView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bricks = mutableListOf<Brick>()
    private var ballX = 0f
    private var ballY = 0f
    private var vx = 5.2f
    private var vy = -7.0f
    private var paddleX = 0f
    private var paddleW = 150f
    private var ballR = 11f
    private var score = 0
    private var lives = 3
    private var level = 1
    private var running = false
    private var gameOver = false
    private var won = false
    private var lastTime = 0L
    private var w = 0f
    private var h = 0f
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val colors = intArrayOf(
        Color.rgb(0, 230, 255), Color.rgb(84, 115, 255),
        Color.rgb(178, 85, 255), Color.rgb(255, 75, 157),
        Color.rgb(255, 173, 66)
    )
    private val rnd = java.util.Random()

    private data class Brick(val rect: RectF, var hp: Int, val color: Int)

    init {
        isFocusable = true
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
    }

    override fun onSizeChanged(width: Int, height: Int, oldw: Int, oldh: Int) {
        w = width.toFloat()
        h = height.toFloat()
        paddleW = w * .25f
        resetBall()
        makeLevel()
    }

    private fun resetBall() {
        ballX = w / 2
        ballY = h * .76f
        vx = if (rnd.nextBoolean()) 5.0f else -5.0f
        vy = -7.0f
        paddleX = w / 2
    }

    private fun makeLevel() {
        bricks.clear()
        val cols = 7
        val gap = 7f
        val margin = 18f
        val bw = (w - margin * 2 - gap * (cols - 1)) / cols
        val bh = 27f
        for (r in 0 until min(5, 3 + level / 2)) {
            for (c in 0 until cols) {
                val left = margin + c * (bw + gap)
                val top = h * .16f + r * (bh + gap)
                val hp = if (level > 1 && (r + c + level) % 4 == 0) 2 else 1
                bricks.add(
                    Brick(
                        RectF(left, top, left + bw, top + bh),
                        hp,
                        colors[(r + c + level - 1) % colors.size]
                    )
                )
            }
        }
    }

    private fun start() {
        if (gameOver || won) {
            score = 0
            lives = 3
            level = 1
            gameOver = false
            won = false
            makeLevel()
        }
        running = true
        resetBall()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (w <= 0f || h <= 0f) return
        drawBackground(canvas)
        drawHud(canvas)
        drawBricks(canvas)
        drawPaddle(canvas)
        drawBall(canvas)
        if (!running) {
            drawOverlay(
                canvas,
                if (gameOver) "GAME OVER" else if (won) "YOU WIN!" else "NEON BREAKER",
                if (gameOver || won) "Tap to play again" else "Tap to start • Drag to move"
            )
        }
        if (running) {
            val now = System.nanoTime()
            if (lastTime == 0L) lastTime = now
            val dt = ((now - lastTime) / 16_666_667f).coerceIn(.4f, 1.8f)
            lastTime = now
            update(dt)
            postInvalidateOnAnimation()
        } else {
            lastTime = 0L
        }
    }

    private fun drawBackground(c: Canvas) {
        c.drawColor(Color.rgb(7, 11, 27))
        paint.shader = LinearGradient(
            0f, 0f, w, h,
            Color.rgb(13, 23, 54), Color.rgb(5, 8, 22),
            Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
        paint.color = Color.argb(28, 70, 130, 255)
        paint.strokeWidth = 1f
        val step = 42f
        var x = 0f
        while (x < w) {
            c.drawLine(x, 0f, x, h, paint)
            x += step
        }
        var y = 0f
        while (y < h) {
            c.drawLine(0f, y, w, y, paint)
            y += step
        }
        for (i in 0..22) {
            val sx = ((i * 97) % w.toInt().coerceAtLeast(1)).toFloat()
            val sy = ((i * 173) % h.toInt().coerceAtLeast(1)).toFloat()
            paint.color = Color.argb(90, 120, 190, 255)
            c.drawCircle(sx, sy, 1.5f, paint)
        }
    }

    private fun drawHud(c: Canvas) {
        paint.shader = null
        paint.textAlign = Paint.Align.LEFT
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        paint.textSize = 17f
        paint.color = Color.WHITE
        c.drawText("SCORE  $score", 22f, 48f, paint)
        paint.textAlign = Paint.Align.RIGHT
        paint.color = Color.rgb(255, 190, 80)
        c.drawText("LEVEL  $level", w - 22f, 48f, paint)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 14f
        paint.color = Color.rgb(130, 160, 210)
        c.drawText("LIVES  ${"♥ ".repeat(lives).trim()}", w / 2, 76f, paint)
    }

    private fun drawBricks(c: Canvas) {
        for (b in bricks) {
            val col = b.color
            glow.color = col
            glow.alpha = 90
            glow.maskFilter = BlurMaskFilter(12f, BlurMaskFilter.Blur.NORMAL)
            c.drawRoundRect(b.rect, 8f, 8f, glow)
            glow.maskFilter = null
            paint.shader = LinearGradient(
                b.rect.left, b.rect.top, b.rect.right, b.rect.bottom,
                lighten(col), col, Shader.TileMode.CLAMP
            )
            c.drawRoundRect(b.rect, 7f, 7f, paint)
            paint.shader = null
            paint.color = Color.argb(100, 255, 255, 255)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.2f
            c.drawRoundRect(b.rect, 7f, 7f, paint)
            paint.style = Paint.Style.FILL
            if (b.hp > 1) {
                paint.color = Color.WHITE
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = 13f
                c.drawText("Ⅱ", b.rect.centerX(), b.rect.centerY() + 5f, paint)
            }
        }
    }

    private fun drawPaddle(c: Canvas) {
        val r = RectF(paddleX - paddleW / 2, h * .88f, paddleX + paddleW / 2, h * .88f + 15f)
        glow.color = Color.rgb(0, 220, 255)
        glow.alpha = 150
        glow.maskFilter = BlurMaskFilter(18f, BlurMaskFilter.Blur.NORMAL)
        c.drawRoundRect(r, 10f, 10f, glow)
        glow.maskFilter = null
        paint.shader = LinearGradient(
            r.left, r.top, r.right, r.bottom,
            Color.WHITE, Color.rgb(0, 170, 255), Shader.TileMode.CLAMP
        )
        c.drawRoundRect(r, 10f, 10f, paint)
        paint.shader = null
    }

    private fun drawBall(c: Canvas) {
        glow.color = Color.rgb(255, 255, 255)
        glow.alpha = 170
        glow.maskFilter = BlurMaskFilter(15f, BlurMaskFilter.Blur.NORMAL)
        c.drawCircle(ballX, ballY, ballR + 2, glow)
        glow.maskFilter = null
        paint.shader = RadialGradient(
            ballX - 3, ballY - 4, ballR * 1.8f,
            Color.WHITE, Color.rgb(0, 220, 255), Shader.TileMode.CLAMP
        )
        c.drawCircle(ballX, ballY, ballR, paint)
        paint.shader = null
    }

    private fun drawOverlay(c: Canvas, title: String, subtitle: String) {
        paint.color = Color.argb(185, 3, 7, 20)
        c.drawRect(0f, 0f, w, h, paint)
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        paint.textSize = 34f
        paint.color = Color.WHITE
        c.drawText(title, w / 2, h * .45f, paint)
        paint.textSize = 16f
        paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        paint.color = Color.rgb(0, 220, 255)
        c.drawText(subtitle, w / 2, h * .45f + 38f, paint)
        paint.textSize = 12f
        paint.color = Color.rgb(140, 160, 200)
        c.drawText("BREAK EVERY BRICK • BEAT YOUR HIGH SCORE", w / 2, h * .45f + 70f, paint)
    }

    private fun update(dt: Float) {
        ballX += vx * dt
        ballY += vy * dt
        if (ballX - ballR < 0) {
            ballX = ballR
            vx = abs(vx)
        }
        if (ballX + ballR > w) {
            ballX = w - ballR
            vx = -abs(vx)
        }
        if (ballY - ballR < 90f) {
            ballY = 90f + ballR
            vy = abs(vy)
        }

        val py = h * .88f
        if (vy > 0 && ballY + ballR >= py && ballY - ballR <= py + 18f &&
            ballX >= paddleX - paddleW / 2 - ballR &&
            ballX <= paddleX + paddleW / 2 + ballR
        ) {
            ballY = py - ballR
            val hit = ((ballX - paddleX) / (paddleW / 2)).coerceIn(-1f, 1f)
            val speed = sqrt(vx * vx + vy * vy).coerceAtMost(13f)
            vx = hit * speed * .95f
            vy = -sqrt((speed * speed - vx * vx).coerceAtLeast(20f))
        }

        val ballRect = RectF(ballX - ballR, ballY - ballR, ballX + ballR, ballY + ballR)
        val it = bricks.iterator()
        while (it.hasNext()) {
            val b = it.next()
            if (RectF.intersects(ballRect, b.rect)) {
                val overlapX = min(ballRect.right - b.rect.left, b.rect.right - ballRect.left)
                val overlapY = min(ballRect.bottom - b.rect.top, b.rect.bottom - ballRect.top)
                if (overlapX < overlapY) vx = -vx else vy = -vy
                b.hp--
                if (b.hp <= 0) {
                    it.remove()
                    score += 10
                } else {
                    score += 5
                }
                break
            }
        }

        if (ballY - ballR > h) {
            lives--
            if (lives <= 0) {
                running = false
                gameOver = true
            } else {
                resetBall()
            }
        }
        if (bricks.isEmpty()) {
            level++
            if (level > 8) {
                running = false
                won = true
            } else {
                makeLevel()
                resetBall()
            }
        }
    }

    private fun lighten(color: Int): Int = Color.rgb(
        min(255, (Color.red(color) * 1.25f).toInt()),
        min(255, (Color.green(color) * 1.25f).toInt()),
        min(255, (Color.blue(color) * 1.25f).toInt())
    )

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                if (!running) start()
                paddleX = event.x.coerceIn(paddleW / 2, w - paddleW / 2)
                invalidate()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                paddleX = event.x.coerceIn(paddleW / 2, w - paddleW / 2)
                return true
            }
        }
        return true
    }
}
