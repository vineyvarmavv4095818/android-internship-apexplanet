package com.vinay.skynow

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.vinay.skynow.data.CitiesResult
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var viewModel: HomeViewModel
    private lateinit var adapter: CityAdapter

    private lateinit var rvCities: RecyclerView
    private lateinit var progress: View
    private lateinit var errorView: View
    private lateinit var tvErrorMessage: TextView
    private lateinit var tvPartialWarning: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.homeHeader).applySystemBarInsets(top = true)

        rvCities = view.findViewById(R.id.rvCities)
        progress = view.findViewById(R.id.progress)
        errorView = view.findViewById(R.id.errorView)
        tvErrorMessage = view.findViewById(R.id.tvErrorMessage)
        tvPartialWarning = view.findViewById(R.id.tvPartialWarning)

        // Phones: 1 column. Tablets / wide screens: 2 columns.
        val columns = if (resources.configuration.screenWidthDp >= 600) 2 else 1
        rvCities.layoutManager = GridLayoutManager(requireContext(), columns)

        adapter = CityAdapter { city -> startActivity(DetailActivity.newIntent(requireContext(), city)) }
        rvCities.adapter = adapter

        // The ViewModel belongs to the Activity, so Home keeps its data while
        // the user visits the Search / Settings tabs.
        viewModel = ViewModelProvider(requireActivity())[HomeViewModel::class.java]

        view.findViewById<MaterialButton>(R.id.btnRetry).setOnClickListener { viewModel.load() }
        tvPartialWarning.setOnClickListener { viewModel.load() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }

        viewModel.loadIfNeeded()
    }

    private fun render(state: UiState<CitiesResult>) {
        progress.isVisible = state is UiState.Loading
        errorView.isVisible = state is UiState.Error
        rvCities.isVisible = state is UiState.Success

        when (state) {
            is UiState.Success -> {
                adapter.submit(state.data.cities, UnitPrefs.isCelsius(requireContext()))
                tvPartialWarning.isVisible = state.data.failed > 0
                if (state.data.failed > 0) {
                    tvPartialWarning.text =
                        getString(R.string.home_partial_warning, state.data.failed)
                }
            }
            is UiState.Error -> {
                tvPartialWarning.isVisible = false
                tvErrorMessage.text = state.cause.toUserMessage(requireContext())
            }
            else -> tvPartialWarning.isVisible = false
        }
    }
}
