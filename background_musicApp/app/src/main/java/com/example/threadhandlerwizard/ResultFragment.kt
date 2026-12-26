package com.example.threadhandlerwizard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.threadhandlerwizard.databinding.FragResultBinding

class ResultFragment : Fragment() {

    private var _binding: FragResultBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WorkViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.workState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is WorkState.Idle -> {
                    binding.tvResult.text = getString(R.string.idle)
                }
                is WorkState.Preparing -> {
                    binding.tvResult.text = getString(R.string.preparing)
                }
                is WorkState.Working -> {
                    binding.tvResult.text = getString(R.string.working)
                }
                is WorkState.Completed -> {
                    binding.tvResult.text = "背景工作結束!"
                }
                is WorkState.Canceled -> {
                    binding.tvResult.text = getString(R.string.canceled)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
