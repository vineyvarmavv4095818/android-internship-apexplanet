package com.vinay.skynow

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class SearchFragment : Fragment(R.layout.fragment_search) {

    private lateinit var viewModel: SearchViewModel
    private lateinit var adapter: CityAdapter

    private lateinit var rvResults: RecyclerView
    private lateinit var emptyState: View
    private lateinit var tvEmptyTitle: TextView
    private lateinit var tvEmptyMessage: TextView
    private lateinit var progress: View
    private lateinit var errorView: View
    private lateinit var tvErrorMessage: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.searchHeader).applySystemBarInsets(top = true)

        rvResults = view.findViewById(R.id.rvResults)
        emptyState = view.findViewById(R.id.emptyState)
        tvEmptyTitle = view.findViewById(R.id.tvEmptyTitle)
        tvEmptyMessage = view.findViewById(R.id.tvEmptyMessage)
        progress = view.findViewById(R.id.progress)
        errorView = view.findViewById(R.id.errorView)
        tvErrorMessage = view.findViewById(R.id.tvErrorMessage)

        val columns = if (resources.configuration.screenWidthDp >= 600) 2 else 1
        rvResults.layoutManager = GridLayoutManager(requireContext(), columns)
        adapter = CityAdapter { city -> startActivity(DetailActivity.newIntent(requireContext(), city)) }
        rvResults.adapter = adapter

        viewModel = ViewModelProvider(requireActivity())[SearchViewModel::class.java]

        val etSearch = view.findViewById<TextInputEditText>(R.id.etSearch)
        // Restore the text typed before switching tabs, *before* we start listening.
        etSearch.setText(viewModel.query)
        etSearch.setSelection(etSearch.text?.length ?: 0)
        etSearch.doAfterTextChanged { viewModel.onQueryChanged(it?.toString().orEmpty()) }
        etSearch.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.searchNow()
                val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(v.windowToken, 0)
                true
            } else {
                false
            }
        }

        view.findViewById<MaterialButton>(R.id.btnRetry).setOnClickListener { viewModel.retry() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    private fun render(state: UiState<List<City>>) {
        val hasResults = state is UiState.Success && state.data.isNotEmpty()
        val showEmpty = state is UiState.Idle || (state is UiState.Success && state.data.isEmpty())

        rvResults.isVisible = hasResults
        emptyState.isVisible = showEmpty
        progress.isVisible = state is UiState.Loading
        errorView.isVisible = state is UiState.Error

        when (state) {
            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    tvEmptyTitle.setText(R.string.search_no_results_title)
                    tvEmptyMessage.setText(R.string.search_no_results_message)
                } else {
                    adapter.submit(state.data, UnitPrefs.isCelsius(requireContext()))
                }
            }
            is UiState.Idle -> {
                tvEmptyTitle.setText(R.string.search_empty_title)
                tvEmptyMessage.setText(R.string.search_empty_message)
            }
            is UiState.Error -> tvErrorMessage.text = state.cause.toUserMessage(requireContext())
            is UiState.Loading -> Unit
        }
    }
}
