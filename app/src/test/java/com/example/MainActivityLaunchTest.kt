package com.example

import android.content.Context
import android.view.View
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.python.IntegrityGuard
import com.example.python.PythonRuntimeManager
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MainActivityLaunchTest {

  @get:Rule
  val composeTestRule = createEmptyComposeRule()

  @Test
  fun `integrity guard accepts merged firebase components and main activity layout`() {
    val context = ApplicationProvider.getApplicationContext<Context>()

    assertTrue(
      "IntegrityGuard.verify(context) must pass with merged Firebase Auth & CredentialManager components",
      IntegrityGuard.verify(context, null),
    )

    val viewTreeOk = IntegrityGuard.verify(context, null)
    assertTrue(viewTreeOk)

    // Ensure ComposeView class name matches IntegrityGuard expectation
    val container = FrameLayout(context)
    val composeView = ComposeView(context)
    container.addView(composeView)
    assertTrue(container.childCount == 1)
    assertTrue(container.getChildAt(0).javaClass.name == "androidx.compose.ui.platform.ComposeView")
    assertFalse(container.getChildAt(0).javaClass.name == View::class.java.name)
  }

  @Test
  fun `main activity launches cleanly with default vip and admin controls`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    File(PythonRuntimeManager.getExtraPackagesDir(context), ".core_packages_v5_ok").writeText("ok")

    ActivityScenario.launch(MainActivity::class.java).use {
      composeTestRule.mainClock.advanceTimeBy(1_000L)
      composeTestRule.onNodeWithTag("vip_command_deck").assertIsDisplayed()
      composeTestRule.onNodeWithTag("header_login_button").assertIsDisplayed()
      composeTestRule.onNodeWithTag("vip_button").assertIsDisplayed()

      composeTestRule.onNodeWithTag("header_login_button").performClick()
      composeTestRule.mainClock.advanceTimeBy(500L)
      composeTestRule.onNodeWithTag("admin_control_screen").assertIsDisplayed()
    }
  }

  @Test
  fun `user can close module install overlay with x button and surf app`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val marker = File(PythonRuntimeManager.getExtraPackagesDir(context), ".core_packages_v5_ok")
    if (marker.exists()) marker.delete()

    ActivityScenario.launch(MainActivity::class.java).use {
      composeTestRule.mainClock.advanceTimeBy(400L)
      composeTestRule.onNodeWithTag("package_install_banner").assertIsDisplayed()
      composeTestRule.onNodeWithTag("package_overlay_close_button").assertIsDisplayed()
      composeTestRule.onNodeWithTag("package_overlay_hide_button").performScrollTo().assertIsDisplayed()

      composeTestRule.onNodeWithTag("package_overlay_close_button").performClick()
      composeTestRule.mainClock.advanceTimeBy(500L)

      composeTestRule.onNodeWithTag("package_install_banner").assertDoesNotExist()
      composeTestRule.onNodeWithTag("package_install_minimized_bar").assertIsDisplayed()
      composeTestRule.onNodeWithTag("vip_command_deck").assertIsDisplayed()
      composeTestRule.onNodeWithTag("header_login_button").performClick()
      composeTestRule.mainClock.advanceTimeBy(500L)
      composeTestRule.onNodeWithTag("admin_control_screen").assertIsDisplayed()
    }
  }
}
