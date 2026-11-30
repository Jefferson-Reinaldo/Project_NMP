package com.example.a38_karhutla

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.a38_karhutla.databinding.ActivityRegisterBinding
import com.example.a38_karhutla.util.GlobalData
import org.json.JSONObject

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.btnRegister.setOnClickListener {
            validateAndRegister()
        }

        binding.btnBackToLogin.setOnClickListener {
            finish()
        }
    }

    private fun validateAndRegister() {
        val name = binding.txtRegisterName.text.toString().trim()
        val username = binding.txtRegisterUsername.text.toString().trim()
        val password = binding.txtRegisterPassword.text.toString().trim()
        val confirmPassword = binding.txtRegisterConfirmPassword.text.toString().trim()

        // Bagian Nama
        if (name.isEmpty()) {
            binding.layoutRegisterName.error = "Nama lengkap tidak boleh kosong"
            return
        } else {
            binding.layoutRegisterName.error = null
        }

        // Bagian Username
        if (username.isEmpty()) {
            binding.layoutRegisterUsername.error = "Username tidak boleh kosong"
            return
        } else if (username.contains(" ")) {
            binding.layoutRegisterUsername.error = "Username tidak boleh mengandung spasi"
            return
        } else {
            binding.layoutRegisterUsername.error = null
        }

        // Bagian isi Password pertama
        if (password.isEmpty()) {
            binding.layoutRegisterPassword.error = "Password tidak boleh kosong"
            return
        } else {
            binding.layoutRegisterPassword.error = null
        }

        // Bagian Konfirmasi Password
        if (confirmPassword.isEmpty()) {
            binding.layoutRegisterConfirmPassword.error = "Konfirmasi password tidak boleh kosong"
            return
        } else if (password != confirmPassword) {
            binding.layoutRegisterConfirmPassword.error = "Konfirmasi password tidak cocok"
            return
        } else {
            binding.layoutRegisterConfirmPassword.error = null
        }

        val selectedRoleId = binding.radioGroupRole.checkedRadioButtonId
        if (selectedRoleId == -1) {
            Toast.makeText(this, "Pilih role akun terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val role = when (selectedRoleId) {
            R.id.rbRoleAdmin -> "admin"
            R.id.rbRoleCustomer -> "user"
            else -> "user"
        }

        performRegister(name, username, password, role)
    }

    private fun performRegister(name: String, username: String, password: String, role: String) {
        binding.progressBarRegister.visibility = View.VISIBLE
        binding.btnRegister.isEnabled = false

        val queue = Volley.newRequestQueue(this)
        val url = GlobalData.BASE_URL + "register.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                binding.progressBarRegister.visibility = View.GONE
                binding.btnRegister.isEnabled = true
                Log.d("RegisterActivity", "Response: $response")

                try {
                    val jsonResponse = JSONObject(response)
                    val result = jsonResponse.getString("result")
                    val message = jsonResponse.optString("message", "Registrasi selesai")

                    if (result == "success") {
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                        finish() // Kembali ke LoginActivity
                    } else {
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Log.e("RegisterActivity", "JSON Parsing Error: ${e.message}")
                    Toast.makeText(this, "Format data server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                binding.progressBarRegister.visibility = View.GONE
                binding.btnRegister.isEnabled = true
                Log.e("RegisterActivity", "Volley Error: ${error.message}")
                Toast.makeText(this, "Gagal terhubung ke server. Pastikan XAMPP aktif.", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["name"] = name
                params["username"] = username
                params["password"] = password
                params["role"] = role
                return params
            }
        }

        queue.add(stringRequest)
    }
}
