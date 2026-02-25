package com.example.ckdv2.model



import kotlinx.coroutines.delay

object LoadingManager {
    private const val NEPHROKID_DELAY = 3000L // 3 seconds to read the kidney facts

    suspend fun showSplash(onDone: () -> Unit) {
        // This is where 'delay' is used correctly inside a suspend function
        delay(NEPHROKID_DELAY)
        onDone()
    }
}