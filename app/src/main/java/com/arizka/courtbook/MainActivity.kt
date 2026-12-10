package com.arizka.courtbook

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private val bookingDisplayList = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val lvBookings = findViewById<ListView>(R.id.lvBookings)
        val btnNewBooking = findViewById<Button>(R.id.btnNewBooking)

        val userEmail = intent.getStringExtra("USER_EMAIL") ?: "Guest"
        val userName = userEmail.substringBefore("@")

        tvWelcome.text = "Hello, $userName"

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, bookingDisplayList)
        lvBookings.adapter = adapter

        // Connect to Cloud Firestore
        db = FirebaseFirestore.getInstance()

        db.collection("bookings").addSnapshotListener { snapshots, error ->
            if (error != null) {
                Toast.makeText(this, "Failed to load data: ${error.message}", Toast.LENGTH_SHORT).show()
                return@addSnapshotListener
            }

            bookingDisplayList.clear()
            if (snapshots != null) {
                for (doc in snapshots) {
                    val item = doc.toObject(Booking::class.java)
                    val summary = """
                        Customer: ${item.customerName}
                        Field: ${item.courtType} (${item.durationHours} Hours)
                        Additional: ${item.extraEquipment}
                        Payment: ${item.paymentMethod} | Total: IDR ${item.totalPrice}
                    """.trimIndent()
                    bookingDisplayList.add(summary)
                }
            }
            adapter.notifyDataSetChanged()
        }

        // go to Form Booking
        btnNewBooking.setOnClickListener {
            val intent = Intent(this, BookingFormActivity::class.java)
            intent.putExtra("USER_EMAIL", userEmail)
            startActivity(intent)
        }
    }
}