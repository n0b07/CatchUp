package com.nob.catchup

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HuntButton() {
    val context = LocalContext.current
    val hunting by TrackingService.running.collectAsStateWithLifecycle()

    val askNotifications = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        TrackingService.start(context)
    }

    if (hunting) {
        OutlinedButton(onClick = { TrackingService.stop(context) }) {
            Text("Stop hunting")
        }
    } else {
        Button(onClick = {
            val needsAsking = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            if (needsAsking) {
                askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                TrackingService.start(context)
            }
        }) {
            Text("Start hunting")
        }
    }
}
