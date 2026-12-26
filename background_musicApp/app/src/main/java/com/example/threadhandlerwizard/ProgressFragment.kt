package com.example.threadhandlerwizard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.threadhandlerwizard.databinding.FragProgressBinding

class ProgressFragment : Fragment() {

    private var _binding: FragProgressBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WorkViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.workState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is WorkState.Idle -> {
                    binding.tvStatus.text = getString(R.string.idle)
                    binding.progressBarHorizontal.progress = 0
                    binding.progressBarCircular.progress = 0
                    binding.tvPercentage.text = ""
                }
                is WorkState.Preparing -> {
                    binding.tvStatus.text = getString(R.string.preparing)
                    binding.progressBarHorizontal.progress = 0
                    binding.progressBarCircular.progress = 0
                    binding.tvPercentage.text = ""
                }
                is WorkState.Working -> {
                    binding.tvStatus.text = "Working... ${state.progress}%"
                    binding.progressBarHorizontal.progress = state.progress
                    binding.progressBarCircular.progress = state.progress
                    binding.tvPercentage.text = "${state.progress}%"
                }
                is WorkState.Completed -> {
                    binding.tvStatus.text = "背景工作結束!"
                    binding.progressBarHorizontal.progress = 100
                    binding.progressBarCircular.progress = 100
                    binding.tvPercentage.text = "100%"
                }
                is WorkState.Canceled -> {
                    binding.tvStatus.text = getString(R.string.canceled)
                    binding.progressBarHorizontal.progress = 0
                    binding.progressBarCircular.progress = 0
                    binding.tvPercentage.text = ""
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
