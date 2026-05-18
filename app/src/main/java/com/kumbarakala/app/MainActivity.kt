package com.kumbarakala.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {

    private val products = listOf(
        Product(
            title = "Curd Pot",
            kannadaName = "ಮೊಸರು ಮಡಿಕೆ",
            category = "Health",
            imageRes = R.drawable.product_curd_pot,
            headline = "Naturally Balanced Curd",
            benefit = "Porous clay keeps curd cool and supports gentle fermentation, helping preserve taste and texture without plastic containers.",
            ecoTip = "Reusable earthenware reduces single-use plastic in everyday kitchens."
        ),
        Product(
            title = "Festival Diya",
            kannadaName = "ದೀಪ",
            category = "Heritage",
            imageRes = R.drawable.product_diya,
            headline = "A Lamp With A Local Soul",
            benefit = "Hand-shaped clay diyas burn cleanly with natural oil and carry the warmth of village craft into modern homes.",
            ecoTip = "Clay returns safely to the earth after use."
        ),
        Product(
            title = "Cooking Pot",
            kannadaName = "ಅಡುಗೆ ಮಡಿಕೆ",
            category = "Cooking",
            imageRes = R.drawable.product_cooking_pot,
            headline = "Slow Food, Better Aroma",
            benefit = "Clay distributes heat slowly, making curries softer, deeper in flavor, and naturally suited for low-oil cooking.",
            ecoTip = "A traditional alternative to coated cookware and disposable packaging."
        ),
        Product(
            title = "Water Pot",
            kannadaName = "ನೀರಿನ ಮಡಿಕೆ",
            category = "Cooling",
            imageRes = R.drawable.product_water_pot,
            headline = "Cool Water Without Electricity",
            benefit = "Tiny pores in fired clay allow natural evaporation, keeping drinking water pleasantly cool in hot weather.",
            ecoTip = "No fridge, no plastic bottle, no extra energy."
        ),
        Product(
            title = "Clay Planter",
            kannadaName = "ಮಣ್ಣಿನ ಕುಂಡ",
            category = "Eco",
            imageRes = R.drawable.product_planter,
            headline = "Healthy Roots, Handmade Home",
            benefit = "Breathable clay helps plant roots avoid excess moisture while adding a warm handmade look to balconies.",
            ecoTip = "Supports local artisans and greener homes."
        ),
        Product(
            title = "Clay Cup",
            kannadaName = "ಮಣ್ಣಿನ ಕಪ್",
            category = "Lifestyle",
            imageRes = R.drawable.product_cup,
            headline = "Earthy Taste, Zero Plastic",
            benefit = "Clay cups add a natural aroma to tea and coffee while avoiding plastic or coated disposable cups.",
            ecoTip = "A simple switch for health-conscious, eco-conscious buyers."
        )
    )

    private var selectedProduct = products.first()
    private lateinit var previewImage: ImageView
    private lateinit var productTitle: TextView
    private lateinit var productBenefit: TextView
    private lateinit var artisanName: EditText
    private lateinit var artisanPhone: EditText
    private var latestCard: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = clayDark
        setContentView(buildContent())
        selectProduct(products.first())
    }

    private fun buildContent(): View {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(ricePaper)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(26))
        }

        root.addView(TextView(this).apply {
            text = "ಕುಂಬಾರ ಕಲೆ"
            textSize = 31f
            setTextColor(clayDark)
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            includeFontPadding = false
        })

        root.addView(TextView(this).apply {
            text = "Digital story cards for clay craft, health benefits, and village heritage."
            textSize = 15f
            setTextColor(earthText)
            setPadding(0, dp(8), 0, dp(18))
        })

        val grid = GridLayout(this).apply {
            columnCount = 2
            useDefaultMargins = true
        }
        products.forEach { product -> grid.addView(productTile(product)) }
        root.addView(grid)

        productTitle = TextView(this).apply {
            textSize = 24f
            setTextColor(clayDark)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(18), 0, dp(4))
        }
        root.addView(productTitle)

        productBenefit = TextView(this).apply {
            textSize = 15f
            setTextColor(earthText)
            setLineSpacing(5f, 1f)
        }
        root.addView(productBenefit)

        root.addView(TextView(this).apply {
            text = "Artisan details"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(clayDark)
            setPadding(0, dp(18), 0, dp(8))
        })

        artisanName = EditText(this).apply {
            hint = "Maker name"
            setText("Sri Lakshmi Pottery")
            setSingleLine(true)
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.input_background)
        }
        root.addView(artisanName, matchWrap())

        artisanPhone = EditText(this).apply {
            hint = "Phone number"
            setText("+91 98765 43210")
            inputType = InputType.TYPE_CLASS_PHONE
            setSingleLine(true)
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.input_background)
        }
        root.addView(artisanPhone, matchWrap(top = 10))

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(14))
        }

        actions.addView(Button(this).apply {
            text = "Generate Card"
            setTextColor(Color.WHITE)
            textSize = 14f
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.button_primary)
            setOnClickListener {
                latestCard = createStoryCard(selectedProduct)
                previewImage.setImageBitmap(latestCard)
                Toast.makeText(this@MainActivity, "Benefit card generated", Toast.LENGTH_SHORT).show()
            }
        }, actionParams())

        actions.addView(Button(this).apply {
            text = "Share WhatsApp"
            setTextColor(Color.WHITE)
            textSize = 14f
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.button_secondary)
            setOnClickListener { shareLatestCard() }
        }, actionParams(left = 10))
        root.addView(actions)

        previewImage = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.card_background)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        root.addView(previewImage, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        scroll.addView(root)
        return scroll
    }

    private fun productTile(product: Product): View {
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.gallery_tile)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            isClickable = true
            isFocusable = true
            setOnClickListener { selectProduct(product) }
        }

        tile.addView(ImageView(this).apply {
            setImageResource(product.imageRes)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(dp(118), dp(102)))

        tile.addView(TextView(this).apply {
            text = product.kannadaName
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(clayDark)
        })

        tile.addView(TextView(this).apply {
            text = product.category
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(green)
        })

        return tile.apply {
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(0, 0, dp(8), dp(10))
            }
        }
    }

    private fun selectProduct(product: Product) {
        selectedProduct = product
        if (::productTitle.isInitialized) {
            productTitle.text = "${product.kannadaName}  |  ${product.title}"
            productBenefit.text = "${product.headline}\n${product.benefit}\n\nEco note: ${product.ecoTip}"
            latestCard = createStoryCard(product)
            previewImage.setImageBitmap(latestCard)
        }
    }

    private fun createStoryCard(product: Product): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        paint.shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            intArrayOf(Color.rgb(255, 248, 234), Color.rgb(242, 197, 146), Color.rgb(150, 71, 43)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null

        paint.color = Color.argb(42, 60, 28, 16)
        repeat(18) { index ->
            val y = 70f + index * 74f
            canvas.drawLine(0f, y, width.toFloat(), y + 32f, paint)
        }

        paint.color = Color.WHITE
        canvas.drawRoundRect(RectF(70f, 64f, 1010f, 1286f), 34f, 34f, paint)

        paint.color = Color.rgb(126, 54, 30)
        canvas.drawRoundRect(RectF(100f, 94f, 980f, 548f), 28f, 28f, paint)

        val drawable = ContextCompat.getDrawable(this, product.imageRes)
        drawable?.bounds = Rect(280, 128, 800, 520)
        drawable?.draw(canvas)

        drawText(canvas, "ಕುಂಬಾರ ಕಲೆ", 112f, 640f, 48f, clayDark, true)
        drawText(canvas, product.kannadaName.uppercase(), 112f, 704f, 42f, terracotta, true)
        drawText(canvas, product.headline, 112f, 780f, 50f, green, true, maxWidth = 850f)
        drawWrappedText(canvas, product.benefit, 112f, 875f, 37f, earthText, 840f, 50f)

        paint.color = Color.rgb(255, 247, 234)
        canvas.drawRoundRect(RectF(112f, 1068f, 968f, 1186f), 22f, 22f, paint)
        drawWrappedText(canvas, "Eco tip: ${product.ecoTip}", 146f, 1122f, 31f, green, 780f, 42f)

        val maker = artisanName.text.toString().trim().ifBlank { "Local Potter" }
        val phone = artisanPhone.text.toString().trim().ifBlank { "Contact available on request" }
        drawText(canvas, "Made by $maker", 112f, 1242f, 31f, clayDark, true)
        drawText(canvas, phone, 112f, 1284f, 29f, terracotta, false)

        return bitmap
    }

    private fun shareLatestCard() {
        val card = latestCard ?: createStoryCard(selectedProduct).also { latestCard = it }
        val dir = File(cacheDir, "shared_cards")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, "kumbara_kala_card.png")
        FileOutputStream(file).use { out -> card.compress(Bitmap.CompressFormat.PNG, 100, out) }

        val uri: Uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val shareText = "${selectedProduct.title}: ${selectedProduct.headline}\nMade by ${artisanName.text}"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            setPackage("com.whatsapp")
        }

        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(fallback, "Share benefit card"))
        }
    }

    private fun drawText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int,
        bold: Boolean,
        maxWidth: Float? = null
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
        if (maxWidth == null || paint.measureText(text) <= maxWidth) {
            canvas.drawText(text, x, y, paint)
        } else {
            drawWrappedText(canvas, text, x, y, size, color, maxWidth, size * 1.16f, bold)
        }
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        size: Float,
        color: Int,
        maxWidth: Float,
        lineHeight: Float,
        bold: Boolean = false
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
        var y = startY
        var line = ""
        text.split(" ").forEach { word ->
            val test = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(test) > maxWidth && line.isNotEmpty()) {
                canvas.drawText(line, x, y, paint)
                y += lineHeight
                line = word
            } else {
                line = test
            }
        }
        if (line.isNotEmpty()) canvas.drawText(line, x, y, paint)
    }

    private fun matchWrap(top: Int = 0): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, dp(top), 0, 0) }
    }

    private fun actionParams(left: Int = 0): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(0, dp(52), 1f).apply {
            setMargins(dp(left), 0, 0, 0)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private data class Product(
        val title: String,
        val kannadaName: String,
        val category: String,
        val imageRes: Int,
        val headline: String,
        val benefit: String,
        val ecoTip: String
    )

    private companion object {
        val clayDark: Int = Color.rgb(62, 39, 35)
        val terracotta: Int = Color.rgb(158, 77, 47)
        val ricePaper: Int = Color.rgb(255, 247, 234)
        val earthText: Int = Color.rgb(91, 61, 47)
        val green: Int = Color.rgb(36, 91, 70)
    }
}
