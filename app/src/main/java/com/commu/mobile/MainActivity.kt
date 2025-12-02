package com.commu.mobile

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.commu.mobile.presentaion.NavigationMap
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM_DEBUG", "Fetching FCM registration token failed", task.exception)
                return@addOnCompleteListener
            }

            // 2. Get new FCM registration token
            val token = task.result

            // 3. Log it (Search for "FCM_TOKEN" in Logcat)
            Log.d("FCM_TOKEN", token)
        }
        enableEdgeToEdge()
        setContent {
            NavigationMap()
        }
    }
}