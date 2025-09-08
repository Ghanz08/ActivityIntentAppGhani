package com.example.intenapp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.intenapp.databinding.ActivitySecondBinding

class SecondActivity : AppCompatActivity() {

    lateinit var binding: ActivitySecondBinding
    
    private var userName: String = ""
    private var userProfession: String = ""
    private var userEmail: String = ""
    private var userAddress: String = ""

    // Activity Result Launcher untuk menerima data dari InputAddressActivity
    val launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val newAddress = data?.getStringExtra(MainActivity.EXTRA_ADDRESS)
            
            if (!newAddress.isNullOrEmpty()) {
                userAddress = newAddress
                updateAddressDisplay(newAddress)
                Toast.makeText(this, "Alamat berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Alamat tidak diperbarui", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivitySecondBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Handle window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        retrieveDataFromIntent()
        setupUI()
        setupClickListeners()
    }
    
    private fun retrieveDataFromIntent() {
        // Mengambil data yang dikirim dari MainActivity
        userName = intent.getStringExtra(MainActivity.EXTRA_NAME) ?: "User"
        userProfession = intent.getStringExtra(MainActivity.EXTRA_PROFESSION) ?: "Unknown"
        userEmail = intent.getStringExtra(MainActivity.EXTRA_EMAIL) ?: "No email"
        userAddress = intent.getStringExtra(MainActivity.EXTRA_ADDRESS) ?: "Alamat belum dilengkapi"
    }
    
    private fun setupUI() {
        with(binding) {
            // Update UI dengan data yang diterima
            txtName.text = "Selamat datang, $userName!"
            txtProfession.text = userProfession
            txtEmail.text = userEmail
            updateAddressDisplay(userAddress)
        }
    }
    
    private fun updateAddressDisplay(address: String) {
        binding.txtAddress.text = if (address == "Alamat belum dilengkapi" || address.isEmpty()) {
            "Alamat belum dilengkapi"
        } else {
            address
        }
        
        // Update text color based on address status
        binding.txtAddress.setTextColor(
            if (address == "Alamat belum dilengkapi" || address.isEmpty()) {
                getColor(R.color.warning)
            } else {
                getColor(R.color.success)
            }
        )
    }
    
    private fun setupClickListeners() {
        with(binding) {
            btnToThirdActivity.setOnClickListener {
                navigateToInputAddressActivity()
            }
            
            btnBack.setOnClickListener {
                finish() // Kembali ke MainActivity
            }
        }
    }
    
    private fun navigateToInputAddressActivity() {
        val intentToInputAddress = Intent(this@SecondActivity, InputAddressActivity::class.java)
        // Kirim data current address jika ada
        intentToInputAddress.putExtra("current_address", userAddress)
        intentToInputAddress.putExtra("user_name", userName)
        launcher.launch(intentToInputAddress)
    }
}