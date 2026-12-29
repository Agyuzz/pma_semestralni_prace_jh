package com.example.vanocni_aplikace

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.Choreographer
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.random.Random

class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    // Jeden padající předmět. "private class" = je vidět jen uvnitř GameView.
    // x, y = střed předmětu; isGift = dárek (true) nebo uhlí (false);
    // speed = rychlost pádu v pixelech za sekundu.
    private class FallingItem(
        var x: Float,
        var y: Float,
        val isGift: Boolean,
        val speed: Float
    )

    // ---------- GRAFIKA ----------
    // Štětce a obrázky vytváříme JEDNOU zde, ne v onDraw. onDraw se volá desítkykrát
    // za sekundu a vytváření nových objektů by hru zpomalovalo.
    private val groundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F2F7FA")            // sníh
    }

    // Pytel z res/drawable/bag.png. "!!" = vím, že zdroj existuje, nebude null.
    private val bagDrawable: Drawable = ContextCompat.getDrawable(context, R.drawable.bag)!!

    // Dárek a uhlí z res/drawable (gift.png, coal.png).
    // BitmapFactory.decodeResource načte obrázek do paměti jako Bitmap.
    // "resources" je vlastnost View, přes kterou se dostaneme ke zdrojům aplikace.
    private val giftBitmap: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.gift)
    private val coalBitmap: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.coal)

    // Štětec pro kreslení bitmap. isFilterBitmap = true = hladké zmenšení obrázku.
    private val spritePaint = Paint().apply { isFilterBitmap = true }

    // ---------- ROZMĚRY A POLOHA ----------
    // Spočítají se v onSizeChanged, až Android zná velikost obrazovky.
    // Souřadnice: počátek je vlevo nahoře, x roste doprava, y roste DOLŮ.
    private var groundHeight = 0f     // výška sněhové zeminy
    private var bagWidth = 0f         // šířka pytle
    private var bagHeight = 0f        // výška pytle
    private var bagTop = 0f           // y horního okraje pytle (pevné, pytel jezdí jen vodorovně)
    private var bagCenterX = 0f       // x středu pytle (to se mění prstem)
    private var itemSize = 0f         // velikost padajícího předmětu (čtverec)

    // ---------- STAV HRY A HERNÍ SMYČKA ----------
    private val items = ArrayList<FallingItem>()   // všechny právě padající předměty
    private var spawnTimer = 0f                    // čas od posledního přidání předmětu (s)
    private var nextSpawn = 0.8f                   // za jak dlouho přijde další (s)
    private val spriteRect = RectF()               // pomocný obdélník, aby se nealokoval v onDraw

    private var running = false
    private var lastFrameNanos = 0L

    // Choreographer volá doFrame před každým snímkem displeje (typicky 60x za sekundu).
    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            // dt = čas od minulého snímku v sekundách. První snímek nemá s čím porovnat, proto 0.
            val dt = if (lastFrameNanos == 0L) 0f
            else (frameTimeNanos - lastFrameNanos) / 1_000_000_000f
            lastFrameNanos = frameTimeNanos

            // coerceAtMost: po delším zaseknutí by dt bylo obří a předměty by "skočily"
            update(dt.coerceAtMost(0.05f))
            invalidate()                                           // překresli (zavolá onDraw)
            Choreographer.getInstance().postFrameCallback(this)    // naplánuj další snímek
        }
    }

    // Spuštění a zastavení smyčky. Volá je fragment podle toho, zda je hra na obrazovce.
    fun start() {
        if (running) return
        running = true
        lastFrameNanos = 0L
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    fun stop() {
        running = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
    }

    // Pojistka: když view zmizí z okna, smyčku zastavíme
    override fun onDetachedFromWindow() {
        stop()
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        groundHeight = h * 0.07f
        bagWidth = w * 0.25f
        // Výška se dopočítá z poměru stran obrázku, aby se pytel nedeformoval
        bagHeight = bagWidth * BAG_ASPECT
        // Pytel stojí na zemi a trochu se "zabořuje" do sněhu (35 % výšky zeminy)
        bagTop = h - groundHeight - bagHeight + groundHeight * 0.35f
        bagCenterX = w / 2f
        itemSize = w * 0.11f
    }

    // ---------- LOGIKA HRY (jeden "tik") ----------
    private fun update(dt: Float) {
        if (width == 0) return                     // velikost ještě není známá

        // 1) Přidávání nových předmětů v náhodných intervalech
        spawnTimer += dt
        if (spawnTimer >= nextSpawn) {
            spawnTimer = 0f
            nextSpawn = 0.6f + Random.nextFloat() * 0.5f    // další za 0,6 až 1,1 s
            spawnItem()
        }

        // 2) Pohyb: nová poloha = stará + rychlost * čas
        for (item in items) {
            item.y += item.speed * dt
        }

        // 3) Úklid: předmět, který dopadl do sněhu, zmizí
        val snowLine = height - groundHeight * 0.6f
        items.removeAll { it.y - itemSize / 2f > snowLine }
    }

    private fun spawnItem() {
        // Náhodná vodorovná poloha tak, aby se předmět celý vešel na obrazovku
        val x = itemSize / 2f + Random.nextFloat() * (width - itemSize)
        val isGift = Random.nextFloat() < 0.7f                  // 70 % dárky, 30 % uhlí
        // Rychlost: 28 % výšky obrazovky za sekundu, +-20 % náhodně
        val speed = height * 0.28f * (0.8f + Random.nextFloat() * 0.4f)
        items.add(FallingItem(x, -itemSize, isGift, speed))     // začíná těsně nad horním okrajem
    }

    // ---------- KRESLENÍ ----------
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Sníh: obdélník přes celou šířku u spodního okraje
        canvas.drawRect(
            0f, height - groundHeight,          // levý horní roh (x, y)
            width.toFloat(), height.toFloat(),  // pravý dolní roh
            groundPaint
        )

        // Padající předměty (kreslíme PŘED pytlem, takže při překryvu zmizí "za" ním)
        for (item in items) {
            spriteRect.set(
                item.x - itemSize / 2f, item.y - itemSize / 2f,
                item.x + itemSize / 2f, item.y + itemSize / 2f
            )
            val sprite = if (item.isGift) giftBitmap else coalBitmap
            // drawBitmap(bitmap, zdrojová část (null = celý obrázek), cílový obdélník, štětec)
            canvas.drawBitmap(sprite, null, spriteRect, spritePaint)
        }

        // Pytel: obdélník, do kterého se obrázek vykreslí (setBounds chce celá čísla)
        bagDrawable.setBounds(
            (bagCenterX - bagWidth / 2f).toInt(),
            bagTop.toInt(),
            (bagCenterX + bagWidth / 2f).toInt(),
            (bagTop + bagHeight).toInt()
        )
        bagDrawable.draw(canvas)
    }

    // ---------- OVLÁDÁNÍ ----------
    // Dotyk: pytel sleduje prst vodorovně.
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                // coerceIn = omez hodnotu do rozsahu, takže pytel nevyjede z obrazovky
                bagCenterX = event.x.coerceIn(bagWidth / 2f, width - bagWidth / 2f)
                return true       // "dotyk jsem zpracoval"
            }
        }
        return super.onTouchEvent(event)
    }

    companion object {
        // Poměr výška / šířka obrázku pytle (376 x 400 px)
        private const val BAG_ASPECT = 376f / 400f
    }
}