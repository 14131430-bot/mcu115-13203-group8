package com.example.threadhandlerwizard

import android.content.Context
import android.content.Intent
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed class WorkState {
    object Idle : WorkState()
    object Preparing : WorkState()
    data class Working(val progress: Int) : WorkState()
    object Completed : WorkState()
    object Canceled : WorkState()
}

class WorkViewModel : ViewModel() {

    private val _workState = MutableLiveData<WorkState>(WorkState.Idle)
    val workState: LiveData<WorkState> = _workState

    private var workJob: Job? = null

    fun startWork(context: Context) {
        // Stop any previous work and music if active
        stopMusic(context)
        workJob?.cancel()

        // Start music service when work starts
        val intent = Intent(context.applicationContext, MusicService::class.java)
        context.applicationContext.startService(intent)

        workJob = viewModelScope.launch {
            // Step 1: Preparing phase
            _workState.value = WorkState.Preparing
            delay(1500)

            // Step 2: Working phase (0% to 100%)
            for (progress in 0..100) {
                if (!isActive) break
                _workState.value = WorkState.Working(progress)
                delay(100)
            }

            // Step 3: Completed phase
            if (isActive) {
                _workState.value = WorkState.Completed
                stopMusic(context)
            }
        }
    }

    fun cancelWork(context: Context) {
        workJob?.cancel()
        workJob = null
        _workState.value = WorkState.Canceled
        stopMusic(context)
    }

    private fun stopMusic(context: Context) {
        val intent = Intent(context.applicationContext, MusicService::class.java)
        context.applicationContext.stopService(intent)
    }

    override fun onCleared() {
        super.onCleared()
        workJob?.cancel()
    }
}
