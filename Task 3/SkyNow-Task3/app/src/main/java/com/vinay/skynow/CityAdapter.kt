package com.vinay.skynow

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/** Shows a list of cities. Used by both the Home and the Search screens. */
class CityAdapter(
    private val onCityClick: (City) -> Unit
) : RecyclerView.Adapter<CityAdapter.CityViewHolder>() {

    private var cities: List<City> = emptyList()
    private var useCelsius: Boolean = true

    /** Replaces the list shown on screen. */
    fun submit(newCities: List<City>, celsius: Boolean) {
        cities = newCities
        useCelsius = celsius
        notifyDataSetChanged()
    }

    class CityViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val content: View = view.findViewById(R.id.cardContent)
        val name: TextView = view.findViewById(R.id.tvCity)
        val condition: TextView = view.findViewById(R.id.tvCondition)
        val temp: TextView = view.findViewById(R.id.tvTemp)
        val icon: ImageView = view.findViewById(R.id.imgWeather)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_city, parent, false)
        return CityViewHolder(v)
    }

    override fun onBindViewHolder(holder: CityViewHolder, position: Int) {
        val city = cities[position]
        val style = WeatherStyles.forCode(city.weatherCode, city.isDay)

        holder.name.text = city.name
        holder.condition.text =
            if (city.region.isBlank()) city.condition else "${city.condition} · ${city.region}"
        holder.temp.text = formatTemp(city.tempC, useCelsius)
        holder.content.setBackgroundResource(style.gradient)
        holder.icon.setImageResource(style.icon)

        holder.itemView.setOnClickListener { onCityClick(city) }
    }

    override fun getItemCount() = cities.size
}
