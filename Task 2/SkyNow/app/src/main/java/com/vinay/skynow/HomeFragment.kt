package com.vinay.skynow

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        view.findViewById<View>(R.id.homeHeader).applySystemBarInsets(top = true)

        val cities = listOf(
            City("Bhilwara", "32°C", "Sunny"),
            City("Jaipur", "30°C", "Cloudy"),
            City("Delhi", "26°C", "Hazy"),
            City("Mumbai", "33°C", "Humid"),
            City("Udaipur", "29°C", "Clear")
        )

        val rv = view.findViewById<RecyclerView>(R.id.rvCities)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = CityAdapter(cities)
        return view
    }
}
