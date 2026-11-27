package com.example.memorina

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val faceImages = listOf(
        R.drawable.cat1,
        R.drawable.cat2,
        R.drawable.cat3,
        R.drawable.cat4,
        R.drawable.cat5,
        R.drawable.cat6,
        R.drawable.cat7,
        R.drawable.cat8
    )

    private val backImage = R.drawable.squarecat

    private var firstCard: ImageView? = null
    private var secondCard: ImageView? = null
    private var isBusy = false
    private var matchedPairs = 0
    private val totalPairs = 8

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(applicationContext).apply {
            orientation = LinearLayout.VERTICAL
        }

        val params = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.MATCH_PARENT,
            1f
        ).apply {
            setMargins(8, 8, 8, 8)
        }

        val cards = mutableListOf<Int>()
        for (img in faceImages) {
            cards.add(img)
            cards.add(img)
        }
        cards.shuffle()

        val cardViews = ArrayList<ImageView>()

        for (imageRes in cards) {
            val imageView = ImageView(applicationContext).apply {
                setImageResource(backImage)
                layoutParams = params
                scaleType = ImageView.ScaleType.CENTER_CROP
                adjustViewBounds = true
                tag = imageRes
                setOnClickListener(cardClickListener)
            }
            cardViews.add(imageView)
        }

        val rows = Array(4) {
            LinearLayout(applicationContext).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            }
        }

        cardViews.forEachIndexed { index, view ->
            val rowIndex = index / 4
            rows[rowIndex].addView(view)
        }

        rows.forEach { layout.addView(it) }
        setContentView(layout)
    }

    private val cardClickListener = View.OnClickListener { view ->
        if (isBusy) return@OnClickListener

        val imageView = view as ImageView

        if (imageView.visibility != View.VISIBLE) return@OnClickListener
        if (imageView == firstCard) return@OnClickListener

        imageView.setImageResource(imageView.tag as Int)

        when {
            firstCard == null -> {
                firstCard = imageView
            }
            secondCard == null -> {
                secondCard = imageView
                isBusy = true
                checkMatch()
            }
        }
    }

    private fun checkMatch() {
        val first = firstCard ?: return
        val second = secondCard ?: return

        lifecycleScope.launch {
            if (first.tag == second.tag) {
                delay(400)
                first.visibility = View.INVISIBLE
                second.visibility = View.INVISIBLE
                first.isClickable = false
                second.isClickable = false

                matchedPairs++
                if (matchedPairs == totalPairs) {
                    Toast.makeText(
                        this@MainActivity,
                        "Вы выиграли!",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } else {
                delay(1000)
                first.setImageResource(backImage)
                second.setImageResource(backImage)
            }

            firstCard = null
            secondCard = null
            isBusy = false
        }
    }
}