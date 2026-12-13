package com.vinay.skynow

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CityAdapter(private val cities: List<City>) :
    RecyclerView.Adapter<CityAdapter.CityViewHolder>() {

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
        val style = WeatherStyles.forCondition(city.condition)

        holder.name.text = city.name
        holder.condition.text = city.condition
        holder.temp.text = city.temp
        holder.content.setBackgroundResource(style.gradient)
        holder.icon.setImageResource(style.icon)

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = android.content.Intent(context, DetailActivity::class.java)
            intent.putExtra("city", city.name)
            intent.putExtra("temp", city.temp)
            intent.putExtra("condition", city.condition)
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = cities.size
}
