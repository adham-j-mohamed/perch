package io.github.adhamjmohamed.perch

import android.content.Intent
import android.os.Bundle
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import io.github.adhamjmohamed.perch.ui.PowerModeActivity

class SettingsFragment : PreferenceFragmentCompat() {
    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)

        // Open PowerModeActivity when the user taps the Power mode preference.
        findPreference<Preference>("power_mode")?.setOnPreferenceClickListener {
            startActivity(Intent(requireContext(), PowerModeActivity::class.java))
            true
        }
    }
}
