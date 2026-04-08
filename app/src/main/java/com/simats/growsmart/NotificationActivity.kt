package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.growsmart.ui.adapters.NotificationAdapter
import com.google.android.material.snackbar.Snackbar
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.simats.growsmart.data.repo.SessionManager
import com.simats.growsmart.data.repo.ApiRepository

class NotificationActivity : AppCompatActivity() {
    private lateinit var sessionManager: SessionManager
    private val apiRepo = ApiRepository()
    private lateinit var adapter: NotificationAdapter
    private lateinit var rvNotifications: RecyclerView
    private lateinit var emptyState: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        sessionManager = SessionManager(this)
        rvNotifications = findViewById(R.id.rvNotifications)
        emptyState = findViewById(R.id.emptyState)

        setupRecyclerView()

        findViewById<View>(R.id.fabAddReminder).setOnClickListener {
            val intent = Intent(this, AddReminderActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        updateList()
    }

    private fun setupRecyclerView() {
        adapter = NotificationAdapter(mutableListOf()) { notification ->
            lifecycleScope.launch {
                apiRepo.markNotificationAsRead(notification.id)
            }
        }
        rvNotifications.layoutManager = LinearLayoutManager(this)
        rvNotifications.adapter = adapter

        // Swipe to Delete
        val swipeHandler = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder): Boolean = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val removedItem = adapter.removeItem(position)
                // In a real app we'd call a delete API here
                // repo.deleteNotification(removedItem.id)
                
                updateEmptyState(adapter.itemCount == 0)

                Snackbar.make(rvNotifications, "Notification removed", Snackbar.LENGTH_LONG)
                    .setAction("Undo") {
                        lifecycleScope.launch {
                            val result = apiRepo.createNotification(removedItem)
                            if (result.isSuccess) {
                                updateList()
                            }
                        }
                    }.show()
            }
        }
        ItemTouchHelper(swipeHandler).attachToRecyclerView(rvNotifications)
        updateEmptyState(adapter.itemCount == 0)
    }

    private fun updateList() {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        lifecycleScope.launch {
            val result = apiRepo.getUserNotifications(userId)
            if (result.isSuccess) {
                val notifications = result.getOrNull() ?: emptyList()
                adapter.updateList(notifications)
                updateEmptyState(notifications.isEmpty())
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            rvNotifications.visibility = View.GONE
            emptyState.visibility = View.VISIBLE
        } else {
            rvNotifications.visibility = View.VISIBLE
            emptyState.visibility = View.GONE
        }
    }
}
