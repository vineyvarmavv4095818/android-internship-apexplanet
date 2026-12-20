package com.vinay.skynow

import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.google.android.material.materialswitch.MaterialSwitch

class SettingsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        view.findViewById<View>(R.id.settingsHeader).applySystemBarInsets(top = true)

        // Reflect what the user is actually seeing (including "follow system").
        val isNightNow = (resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        val switchDark = view.findViewById<MaterialSwitch>(R.id.switchDark)
        switchDark.isChecked = isNightNow

        switchDark.setOnCheckedChangeListener { _, isChecked ->
            val mode = if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
            ThemePrefs.save(requireContext().applicationContext, mode)
            AppCompatDelegate.setDefaultNightMode(mode)
        }

        // °C / °F. Home, Search and Detail read this value when they are shown.
        val switchCelsius = view.findViewById<MaterialSwitch>(R.id.switchCelsius)
        switchCelsius.isChecked = UnitPrefs.isCelsius(requireContext())
        switchCelsius.setOnCheckedChangeListener { _, isChecked ->
            UnitPrefs.setCelsius(requireContext().applicationContext, isChecked)
        }
        return view
    }
}
