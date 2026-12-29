package com.example.vanocni_aplikace

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.Choreographer
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.sqrt
import kotlin.random.Random

class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    // Jeden padající předmět. x, y = střed; isGift = dárek (true) / uhlí (false);
    // speed = rychlost pádu v pixelech za sekundu.
    private class FallingItem(
        var x: Float,
        var y: Float,
        val isGift: Boolean,
        val speed: Float
    )

    // ---------- NOVÉ: SPOJENÍ S FRAGMENTEM ----------
    // Funkce, kterou nastaví fragment. GameView ji zavolá při konci hry a předá skóre.
    // "((Int) -> Unit)?" = funkce, která dostane Int a nic nevrací; může být null.
    var onGameOver: ((Int) -> Unit)? = null
    // Výška stavové lišty. Nastaví ji fragment. Texty skóre a životů se o ni posunou níž,
    // aby je nepřekryly hodiny a výřez kamery.
    var topInset = 0f

    // ---------- GRAFIKA ----------
    private val groundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F2F7FA")            // sníh
    }
    private val bagDrawable: Drawable = ContextCompat.getDrawable(context, R.drawable.bag)!!
    private val giftBitmap: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.gift)
    private val coalBitmap: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.coal)
    private val spritePaint = Paint().apply { isFilterBitmap = true }

    // NOVÉ: štětce pro texty nad hrou (skóre uprostřed, životy vpravo).
    // setShadowLayer = jemný černý stín, aby byl text čitelný na jakémkoli pozadí.
    private val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        setShadowLayer(6f, 0f, 3f, Color.BLACK)
    }
    private val livesPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.RIGHT
        setShadowLayer(6f, 0f, 3f, Color.BLACK)
    }

    // ---------- ROZMĚRY A POLOHA ----------
    private var groundHeight = 0f
    private var bagWidth = 0f
    private var bagHeight = 0f
    private var bagTop = 0f
    private var bagCenterX = 0f
    private var itemSize = 0f
    private var hudPadding = 0f        // NOVÉ: odsazení textů od okraje
    private var hudBaseline = 0f       // NOVÉ: y souřadnice, na které stojí text skóre a životů

    // ---------- STAV HRY ----------
    private val items = ArrayList<FallingItem>()
    private var spawnTimer = 0f
    private var nextSpawn = 0.8f
    private val spriteRect = RectF()

    // NOVÉ: skóre, životy a jejich texty.
    // Texty si držíme hotové a měníme je jen při změně, protože skládání textu
    // v onDraw by se dělo 60x za sekundu a zbytečně vytvářelo objekty.
    private var score = 0
    private var lives = MAX_LIVES
    private var scoreText = "0"
    private var livesText = buildLivesText(MAX_LIVES)
    private var gameOver = false

    private var running = false
    private var lastFrameNanos = 0L

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            val dt = if (lastFrameNanos == 0L) 0f
            else (frameTimeNanos - lastFrameNanos) / 1_000_000_000f
            lastFrameNanos = frameTimeNanos

            update(dt.coerceAtMost(0.05f))
            invalidate()
            // Další snímek plánujeme jen když hra stále běží (update mohl hru ukončit)
            if (running) Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun start() {
        if (running || gameOver) return      // po konci hry už se znovu nespouští
        running = true
        lastFrameNanos = 0L
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    fun stop() {
        running = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
    }

    override fun onDetachedFromWindow() {
        stop()
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        groundHeight = h * 0.07f
        bagWidth = w * 0.25f
        bagHeight = bagWidth * BAG_ASPECT
        bagTop = h - groundHeight - bagHeight + groundHeight * 0.35f
        bagCenterX = w / 2f
        itemSize = w * 0.11f

        // NOVÉ: velikost textů podle šířky displeje
        val hudTextSize = w * 0.075f
        scorePaint.textSize = hudTextSize
        livesPaint.textSize = hudTextSize
        hudPadding = w * 0.04f
        hudBaseline = hudPadding + hudTextSize
    }

    // Násobič obtížnosti. Roste s každým chyceným dárkem a nemá strop.
    // Do skóre 40 roste rychle (každý bod +0,03, na 40 bodech je 2,2),
    // potom pomaleji (každý bod +0,01), aby hra zůstala po dlouhou dobu hratelná.
    private fun difficulty(): Float =
        if (score <= 40) 1f + score * 0.03f
        else 2.2f + (score - 40) * 0.01f
    // ---------- LOGIKA HRY (jeden "tik") ----------
    private fun update(dt: Float) {
        if (width == 0 || gameOver) return

        // 1) Přidávání předmětů. S rostoucí obtížností chodí častěji.
        spawnTimer += dt
        if (spawnTimer >= nextSpawn) {
            spawnTimer = 0f
            nextSpawn = (0.6f + Random.nextFloat() * 0.5f) / sqrt(difficulty())
            spawnItem()
        }

        // 2) NOVÉ: chytací zóna = obdélník v otvoru pytle (počítá se podle aktuální polohy pytle)
        val catchLeft = bagCenterX - bagWidth * 0.38f
        val catchRight = bagCenterX + bagWidth * 0.38f
        val catchTop = bagTop + bagHeight * 0.20f
        val catchBottom = bagTop + bagHeight * 0.55f
        val snowLine = height - groundHeight * 0.6f

        // 3) Pohyb a kontrola kolizí. Používáme iterator, protože při procházení
        //    seznamu smíme předměty mazat jedině přes něj.
        val iterator = items.iterator()
        while (iterator.hasNext()) {
            val item = iterator.next()
            item.y += item.speed * dt                       // nová poloha = stará + rychlost * čas

            if (item.x in catchLeft..catchRight && item.y in catchTop..catchBottom) {
                // Střed předmětu je v otvoru pytle => chyceno
                if (item.isGift) {
                    score++
                    scoreText = score.toString()
                } else {
                    lives--
                    livesText = buildLivesText(lives)
                    // Krátké zavibrování jako zpětná vazba, že jsi chytil uhlí
                    performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                }
                iterator.remove()
            } else if (item.y - itemSize / 2f > snowLine) {
                // Dopadl do sněhu (zmeškaný dárek nic netrestá)
                iterator.remove()
            }
        }

        // 4) NOVÉ: konec hry při ztrátě posledního života
        if (lives <= 0) {
            gameOver = true
            stop()
            onGameOver?.invoke(score)      // "?." = zavolej jen pokud funkce není null
        }
    }

    private fun spawnItem() {
        val x = itemSize / 2f + Random.nextFloat() * (width - itemSize)
        // Šance na uhlí: na začátku 30 %, s každým bodem o 0,3 % víc,
        // nejvýš 45 % (to se dosáhne při skóre 50). Zbytek jsou dárky.
        val coalChance = 0.30f + (score * 0.003f).coerceAtMost(0.15f)
        val isGift = Random.nextFloat() >= coalChance
        // Rychlost roste s obtížností
        val speed = height * 0.28f * difficulty() * (0.8f + Random.nextFloat() * 0.4f)
        items.add(FallingItem(x, -itemSize, isGift, speed))
    }

    // NOVÉ: text se životy, např. 2 životy => "❤️❤️🖤" (zbylá srdce černě)
    private fun buildLivesText(current: Int): String =
        "❤️".repeat(current) + "🖤".repeat(MAX_LIVES - current)

    // ---------- KRESLENÍ ----------
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawRect(
            0f, height - groundHeight,
            width.toFloat(), height.toFloat(),
            groundPaint
        )

        for (item in items) {
            spriteRect.set(
                item.x - itemSize / 2f, item.y - itemSize / 2f,
                item.x + itemSize / 2f, item.y + itemSize / 2f
            )
            val sprite = if (item.isGift) giftBitmap else coalBitmap
            canvas.drawBitmap(sprite, null, spriteRect, spritePaint)
        }

        bagDrawable.setBounds(
            (bagCenterX - bagWidth / 2f).toInt(),
            bagTop.toInt(),
            (bagCenterX + bagWidth / 2f).toInt(),
            (bagTop + bagHeight).toInt()
        )
        bagDrawable.draw(canvas)

        // NOVÉ: texty nahoře. drawText(text, x, y, štětec), kde y je "účaří" (spodek písmen).
        canvas.drawText(scoreText, width / 2f, hudBaseline + topInset, scorePaint)
        canvas.drawText(livesText, width - hudPadding, hudBaseline + topInset, livesPaint)
    }

    // ---------- OVLÁDÁNÍ ----------
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                bagCenterX = event.x.coerceIn(bagWidth / 2f, width - bagWidth / 2f)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    companion object {
        private const val BAG_ASPECT = 376f / 400f
        private const val MAX_LIVES = 3          // NOVÉ: počet životů na začátku hry
    }
}