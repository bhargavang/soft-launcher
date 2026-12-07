package com.bhargavangadi.soft

import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.bhargavangadi.soft.ui.HostActions
import com.bhargavangadi.soft.ui.SoftApp

class MainActivity : ComponentActivity() {
    private lateinit var vm: HomeModel
    private var stopped = false

    private val askPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        vm.onResume(cameBack = false)
    }
    private val askHomeRole = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        vm.onResume(cameBack = false)
    }

    /** Keeps the app list right when apps are installed, updated or removed. */
    private val appsChanged = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) = vm.reloadApps()
        override fun onPackageAdded(packageName: String, user: UserHandle) = vm.reloadApps()
        override fun onPackageChanged(packageName: String, user: UserHandle) = vm.reloadApps()
        override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) = vm.reloadApps()
        override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) = vm.reloadApps()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        vm = HomeModel(applicationContext, lifecycleScope)
        getSystemService(LauncherApps::class.java).registerCallback(appsChanged, Handler(Looper.getMainLooper()))
        setContent {
            SoftApp(
                vm,
                HostActions(
                    requestHome = ::requestHomeRole,
                    requestPermission = { askPermission.launch(it) },
                ),
            )
        }
    }

    override fun onResume() {
        super.onResume()
        vm.onResume(cameBack = stopped)
        stopped = false
    }

    override fun onStop() {
        super.onStop()
        stopped = true
        vm.closeOverlays()
    }

    /** Pressing Home while already home closes any sheet and goes back to page 1. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        vm.onHomePressed()
    }

    override fun onDestroy() {
        getSystemService(LauncherApps::class.java).unregisterCallback(appsChanged)
        super.onDestroy()
    }

    private fun requestHomeRole() {
        if (Build.VERSION.SDK_INT >= 29) {
            val roles = getSystemService(RoleManager::class.java)
            if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_HOME) && !roles.isRoleHeld(RoleManager.ROLE_HOME)) {
                askHomeRole.launch(roles.createRequestRoleIntent(RoleManager.ROLE_HOME))
                return
            }
        }
        SystemBits.homeSettings(this)
    }
}
