package com.simats.growsmart.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.simats.growsmart.R
import android.widget.TextView
import android.widget.Toast
import android.widget.ImageButton
import androidx.appcompat.app.AlertDialog
import android.content.Intent
import com.simats.growsmart.EditProfileActivity
import com.simats.growsmart.LoginActivity
import com.simats.growsmart.SettingsActivity
import com.simats.growsmart.LegalActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.simats.growsmart.data.repo.SessionManager
import com.simats.growsmart.data.repo.ApiRepository
import com.simats.growsmart.data.remote.*
import com.bumptech.glide.Glide
import android.widget.ImageView

class ProfileFragment : Fragment() {
    private lateinit var sessionManager: SessionManager
    private val apiRepo = ApiRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)
        sessionManager = SessionManager(requireContext())
        
        // Click Listeners
        view.findViewById<View>(R.id.btnBack)?.setOnClickListener {
            activity?.onBackPressed()
        }

        view.findViewById<View>(R.id.btnEditProfile)?.setOnClickListener {
            startActivity(Intent(context, EditProfileActivity::class.java))
        }

        view.findViewById<View>(R.id.btnLogout)?.setOnClickListener {
            showLogoutConfirmation()
        }

        // New Row listeners
        view.findViewById<View>(R.id.rowSettings)?.setOnClickListener {
            startActivity(Intent(context, SettingsActivity::class.java))
        }

        view.findViewById<View>(R.id.rowTerms)?.setOnClickListener {
            val intent = Intent(context, LegalActivity::class.java)
            intent.putExtra("TYPE", "TERMS")
            startActivity(intent)
        }

        view.findViewById<View>(R.id.rowPrivacy)?.setOnClickListener {
            val intent = Intent(context, LegalActivity::class.java)
            intent.putExtra("TYPE", "PRIVACY")
            startActivity(intent)
        }

        loadProfileData(view)
        return view
    }

    override fun onResume() {
        super.onResume()
        view?.let { loadProfileData(it) }
    }

    private fun loadProfileData(view: View) {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        // Set Basic info from session immediately
        val rawName = sessionManager.getUserName()
        val formattedName = rawName.split(" ").joinToString(" ") { it.replaceFirstChar { c -> if (c.isLowerCase()) c.titlecase() else c.toString() } }
        view.findViewById<TextView>(R.id.tvProfileName)?.text = formattedName
        view.findViewById<TextView>(R.id.tvProfileEmail)?.text = sessionManager.getUserEmail()

        // Fetch remaining details from API
        viewLifecycleOwner.lifecycleScope.launch {
            val result = apiRepo.getProfile(userId)
            if (result.isSuccess) {
                val profile = result.getOrNull()
                view.findViewById<TextView>(R.id.tvGardenType)?.text = profile?.userType ?: "N/A"
                view.findViewById<TextView>(R.id.tvLocation)?.text = profile?.location ?: "N/A"
                view.findViewById<TextView>(R.id.tvGardenSize)?.text = profile?.gardenSize ?: "N/A"
            } else {
                // Fallback or Toast error
                view.findViewById<TextView>(R.id.tvGardenType)?.text = "Error"
            }
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                sessionManager.logout()
                val intent = Intent(context, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
