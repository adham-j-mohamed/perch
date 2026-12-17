package io.github.adhamjmohamed.perch

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LaunchActivityTest {

    @Test
    fun mainActivity_reachesResumed() {
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        scenario.use {
            assert(it.state == Lifecycle.State.RESUMED)
        }
    }

    @Test
    fun settingsActivity_reachesResumed() {
        val scenario = ActivityScenario.launch(SettingsActivity::class.java)
        scenario.use {
            assert(it.state == Lifecycle.State.RESUMED)
        }
    }

    @Test
    fun setupGuideActivity_reachesResumed() {
        val scenario = ActivityScenario.launch(SetupGuideActivity::class.java)
        scenario.use {
            assert(it.state == Lifecycle.State.RESUMED)
        }
    }
}
