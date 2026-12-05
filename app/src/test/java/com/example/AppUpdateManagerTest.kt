package com.example

import com.example.update.AppUpdateManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {

    @Test
    fun `detects newer remote version by versionCode or semver`() {
        assertTrue(
            AppUpdateManager.isRemoteNewer(
                remoteVersion = "v1.2.6",
                remoteVersionCode = 9,
                localVersionName = "1.2.5",
                localVersionCode = 8,
            )
        )
        assertTrue(
            AppUpdateManager.isRemoteNewer(
                remoteVersion = "1.2.6",
                remoteVersionCode = 8,
                localVersionName = "1.2.5",
                localVersionCode = 8,
            )
        )
        assertTrue(
            AppUpdateManager.isRemoteNewer(
                remoteVersion = "v1.2.5",
                remoteVersionCode = 9,
                localVersionName = "1.2.5",
                localVersionCode = 8,
            )
        )
        assertFalse(
            AppUpdateManager.isRemoteNewer(
                remoteVersion = "v1.2.5",
                remoteVersionCode = 8,
                localVersionName = "1.2.5",
                localVersionCode = 8,
            )
        )
        assertFalse(
            AppUpdateManager.isRemoteNewer(
                remoteVersion = "v1.2.4",
                remoteVersionCode = 7,
                localVersionName = "1.2.5",
                localVersionCode = 8,
            )
        )
    }

    @Test
    fun `formats megabytes cleanly`() {
        val mb = AppUpdateManager.formatMegabytes(18_664_653L)
        assertEquals("17.8 MB", mb)
    }
}
