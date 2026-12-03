package com.nob.catchup

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

enum class LocationAccess { NotAsked, Precise, Approximate, Denied, Blocked }

private fun hasPermission(context: Context, permission: String) =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

private fun readAccess(activity: Activity, askedBefore: Boolean): LocationAccess = when {
    hasPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) -> LocationAccess.Precise
    hasPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION) -> LocationAccess.Approximate
    !askedBefore -> LocationAccess.NotAsked
    activity.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> LocationAccess.Denied
    else -> LocationAccess.Blocked
}

@Composable
fun LocationPermissionGate(content: @Composable () -> Unit) {
    val activity = requireNotNull(LocalActivity.current)
    var askedBefore by rememberSaveable { mutableStateOf(false) }
    var access by remember { mutableStateOf(readAccess(activity, askedBefore)) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        askedBefore = true
        access = readAccess(activity, true)
    }

    LifecycleResumeEffect(Unit) {
        access = readAccess(activity, askedBefore)
        onPauseOrDispose { }
    }

    val ask: () -> Unit = {
        launcher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
    val openSettings: () -> Unit = {
        activity.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", activity.packageName, null)
            )
        )
    }

    when (access) {
        LocationAccess.Precise -> content()
        LocationAccess.NotAsked -> PermissionMessage(
            "catch_up needs your precise location to put you on the radar.",
            "Allow location", ask
        )
        LocationAccess.Approximate -> PermissionMessage(
            "You allowed only approximate location. It can be off by more than a kilometre, which is too rough for the radar.",
            "Allow precise location", ask,
            "Open settings", openSettings
        )
        LocationAccess.Denied -> PermissionMessage(
            "Without location the radar can't show where you are.",
            "Try again", ask
        )
        LocationAccess.Blocked -> PermissionMessage(
            "Location is turned off for catch_up. Open Settings, go to Permissions, then Location, and choose Allow with Precise on.",
            "Open settings", openSettings
        )
    }
}

@Composable
fun PermissionMessage(
    message: String,
    buttonText: String,
    onClick: () -> Unit,
    secondText: String? = null,
    onSecond: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onClick) { Text(buttonText) }
        if (secondText != null) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onSecond) { Text(secondText) }
        }
    }
}
