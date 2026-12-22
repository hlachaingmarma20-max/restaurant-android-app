package com.example.restaurantapp

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var db: DatabaseReference
    private lateinit var status: TextView
    private lateinit var ordersBox: LinearLayout
    private val seen = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createChannel()
        askNotificationPermission()
        FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        db = FirebaseDatabase.getInstance().reference
        buildScreen()
        listenForOrders()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22, 28, 22, 18); setBackgroundColor(0xFFF4F7F5.toInt()) }
        val heading = TextView(this).apply { text = "Restaurant Manager\nরেস্টুরেন্ট ম্যানেজার"; textSize = 24f; setTextColor(0xFF103D32.toInt()); gravity = Gravity.CENTER; setPadding(8, 16, 8, 20) }
        status = TextView(this).apply { text = "সংযোগ: Firebase সেটআপের অপেক্ষায়"; textSize = 14f; setPadding(8, 10, 8, 10) }
        val add = Button(this).apply { text = "নমুনা অর্ডার যোগ করুন / Add Test Order"; setOnClickListener { addTestOrder() } }
        val title = TextView(this).apply { text = "নতুন অর্ডার / New Orders"; textSize = 20f; setTextColor(0xFF202A26.toInt()); setPadding(4, 18, 4, 8) }
        ordersBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(heading); root.addView(status); root.addView(add); root.addView(title); root.addView(ordersBox)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun listenForOrders() {
        db.child("orders").orderByChild("createdAt").addChildEventListener(object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val id = snapshot.key ?: return
                val table = snapshot.child("table").getValue(String::class.java) ?: "?"
                val items = snapshot.child("items").getValue(String::class.java) ?: "অর্ডার"
                val total = snapshot.child("total").getValue(Long::class.java) ?: 0L
                val state = snapshot.child("status").getValue(String::class.java) ?: "নতুন"
                runOnUiThread {
                    status.text = "সংযুক্ত / Connected • অর্ডার: ${ordersBox.childCount + 1}"
                    val card = TextView(this@MainActivity).apply {
                        text = "টেবিল $table  •  ৳$total\n$items\nঅবস্থা: $state"
                        textSize = 16f; setTextColor(0xFF17231E.toInt()); setPadding(16, 16, 16, 16)
                        setBackgroundColor(0xFFFFFFFF.toInt())
                    }
                    ordersBox.addView(card, 0)
                }
                if (seen.add(id) && snapshot.child("status").getValue(String::class.java) == "NEW") {
                    showLocalNotification("নতুন অর্ডার • টেবিল $table", "$items | মোট ৳$total")
                }
            }
            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) { runOnUiThread { status.text = "সংযোগ সমস্যা: ${error.message}" } }
        })
    }

    private fun addTestOrder() {
        val id = db.child("orders").push().key ?: return
        val data = mapOf("table" to "1", "items" to "চিকেন বিরিয়ানি × 1", "total" to 180L,
            "status" to "NEW", "createdAt" to System.currentTimeMillis())
        db.child("orders").child(id).setValue(data).addOnSuccessListener {
            Toast.makeText(this, "নমুনা অর্ডার পাঠানো হয়েছে", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener { Toast.makeText(this, "Firebase সেটআপ/ইন্টারনেট পরীক্ষা করুন", Toast.LENGTH_LONG).show() }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("restaurant_orders", "Restaurant Orders", NotificationManager.IMPORTANCE_HIGH)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 501)
        }
    }

    private fun showLocalNotification(title: String, body: String) {
        val notification = NotificationCompat.Builder(this, "restaurant_orders")
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(title).setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body)).setPriority(NotificationCompat.PRIORITY_HIGH).build()
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify((System.currentTimeMillis() % 100000).toInt(), notification)
    }
}
