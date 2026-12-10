package com.arizka.courtbook

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class BookingFormActivity : AppCompatActivity() {

    private var selectedHours = 1
    private var pricePerHour = 100000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_form)

        val userEmail = intent.getStringExtra("USER_EMAIL") ?: "Guest"

        val etCustomerName = findViewById<EditText>(R.id.etCustomerName)
        val spinnerCourt = findViewById<Spinner>(R.id.spinnerCourt)
        val tvDurationLabel = findViewById<TextView>(R.id.tvDurationLabel)
        val seekBarDuration = findViewById<SeekBar>(R.id.seekBarDuration)
        val cbBallShuttle = findViewById<CheckBox>(R.id.cbBallShuttle)
        val cbVestRacket = findViewById<CheckBox>(R.id.cbVestRacket)
        val rgPayment = findViewById<RadioGroup>(R.id.rgPayment)
        val tvTotalPrice = findViewById<TextView>(R.id.tvTotalPrice)
        val btnSubmitBooking = findViewById<Button>(R.id.btnSubmitBooking)

        // Data Spinner
        val courts = arrayOf(
            "Synthetic Futsal Court A (IDR 100,000/hour)",
            "Vinyl Futsal Court B (IDR 120,000/hour)",
            "Badminton Court 1 (IDR 50,000/hour)",
            "Badminton Court 2 (IDR 50,000/hour)"
        )
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, courts)
        spinnerCourt.adapter = spinnerAdapter

        fun calculateTotal(): Int {
            var total = pricePerHour * selectedHours
            if (cbBallShuttle.isChecked) total += 15000
            if (cbVestRacket.isChecked) total += 15000
            tvTotalPrice.text = "Total Estimate: IDR $total"
            return total
        }

        // Listener Spinner
        spinnerCourt.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                pricePerHour = when (position) {
                    0 -> 100000
                    1 -> 120000
                    else -> 50000
                }
                calculateTotal()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Listener SeekBar (0..4 dikonversi jadi 1..5 jam)
        seekBarDuration.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                selectedHours = progress + 1
                tvDurationLabel.text = "Play Duration: $selectedHours Hours"
                calculateTotal()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Listener Checkbox
        cbBallShuttle.setOnCheckedChangeListener { _, _ -> calculateTotal() }
        cbVestRacket.setOnCheckedChangeListener { _, _ -> calculateTotal() }

        // Tombol Simpan ke Cloud Firestore
        btnSubmitBooking.setOnClickListener {
            val customerName = etCustomerName.text.toString().trim()
            if (customerName.isEmpty()) {
                Toast.makeText(this, "The customer's name must be provided.!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedCourt = spinnerCourt.selectedItem.toString().substringBefore(" (")

            val extrasList = mutableListOf<String>()
            if (cbBallShuttle.isChecked) extrasList.add("Ball/Shuttlecock")
            if (cbVestRacket.isChecked) extrasList.add("Vest/Racket")
            val extraText = if (extrasList.isEmpty()) "Nothing" else extrasList.joinToString(", ")

            val selectedRadioId = rgPayment.checkedRadioButtonId
            val paymentMethod = findViewById<RadioButton>(selectedRadioId).text.toString()

            val totalPrice = calculateTotal()

            btnSubmitBooking.isEnabled = false
            btnSubmitBooking.text = "Saving..."

            val db = FirebaseFirestore.getInstance()
            val docRef = db.collection("bookings").document()

            val newBooking = Booking(
                bookingId = docRef.id,
                userEmail = userEmail,
                customerName = customerName,
                courtType = selectedCourt,
                durationHours = selectedHours,
                extraEquipment = extraText,
                paymentMethod = paymentMethod,
                totalPrice = totalPrice
            )

            docRef.set(newBooking)
                .addOnSuccessListener {
                    Toast.makeText(this, "Booking successfully saved!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    btnSubmitBooking.isEnabled = true
                    btnSubmitBooking.text = "Booking Confirmation"
                    Toast.makeText(this, "Failed to save: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}