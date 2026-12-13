package com.vinay.skynow

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class DetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupEdgeToEdge(darkNavigationBar = true)
        setContentView(R.layout.activity_detail)

        findViewById<View>(R.id.detailContent).applySystemBarInsets(top = true, bottom = true)

        val city = intent.getStringExtra("city")
        val temp = intent.getStringExtra("temp")
        val condition = intent.getStringExtra("condition")

        val style = WeatherStyles.forCondition(condition)
        findViewById<View>(R.id.detailRoot).setBackgroundResource(style.gradient)
        findViewById<ImageView>(R.id.imgDetailIcon).setImageResource(style.icon)

        findViewById<TextView>(R.id.tvDetailCity).text = city
        findViewById<TextView>(R.id.tvDetailTemp).text = temp
        findViewById<TextView>(R.id.tvDetailCondition).text = condition

        findViewById<MaterialButton>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }
}
