package com.commu.mobile.presentation.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner

import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlin.coroutines.cancellation.CancellationException

@Composable
fun BingPoller(onResume:()-> Unit, sendBingRequest:()-> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(lifecycleOwner) {
        // This block starts when the composable enters the screen

        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            // This block executes ONLY when the app is in the Foreground (Resumed)
            // It automatically cancels when the app goes to Background (Paused)
            // and restarts from the beginning when the app returns.
            onResume()
            while (true) {
                while (true) {
                    try {
                        sendBingRequest()
                        delay(20_000L)
                    } catch (e: CancellationException) {
                        // CRITICAL: If the lifecycle asks us to stop,
                        // we must throw this to let the coroutine die.
                        throw e
                    } catch (e: Exception) {
                        // Handle ONLY network/logic errors here
                        e.printStackTrace()
                    }
                }
            }
        }
    }
}

