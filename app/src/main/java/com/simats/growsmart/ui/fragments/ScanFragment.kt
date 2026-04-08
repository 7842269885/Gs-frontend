package com.simats.growsmart.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.simats.growsmart.PlantHealthScannerActivity
import com.simats.growsmart.R

class ScanFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_scan, container, false)
        
        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            (activity as? com.simats.growsmart.MainActivity)?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_home
        }

        view.findViewById<View>(R.id.cardIdentify).setOnClickListener {
            val intent = Intent(context, PlantHealthScannerActivity::class.java)
            intent.putExtra(PlantHealthScannerActivity.EXTRA_SCAN_MODE, PlantHealthScannerActivity.MODE_PLANT_ID)
            startActivity(intent)
        }

        view.findViewById<View>(R.id.cardHealth).setOnClickListener {
            val intent = Intent(context, PlantHealthScannerActivity::class.java)
            intent.putExtra(PlantHealthScannerActivity.EXTRA_SCAN_MODE, PlantHealthScannerActivity.MODE_HEALTH_SCAN)
            startActivity(intent)
        }

        return view
    }
}
