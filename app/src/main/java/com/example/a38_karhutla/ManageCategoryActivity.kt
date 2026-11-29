package com.example.a38_karhutla

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.a38_karhutla.adapter.AdminCategoryAdapter
import com.example.a38_karhutla.databinding.ActivityManageCategoryBinding
import com.example.a38_karhutla.model.Category
import com.example.a38_karhutla.util.GlobalData
import org.json.JSONObject

class ManageCategoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageCategoryBinding
    private val categories = ArrayList<Category>()
    private lateinit var adapter: AdminCategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.appBarManageCategory.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbarManageCategory.setNavigationOnClickListener {
            finish()
        }

        setupRecyclerView()

        binding.btnAddCategory.setOnClickListener {
            validateAndAddCategory()
        }
    }

    override fun onResume() {
        super.onResume()
        loadCategoriesFromApi()
    }

    private fun setupRecyclerView() {
        binding.rvAdminCategories.layoutManager = LinearLayoutManager(this)
        adapter = AdminCategoryAdapter(categories) { category ->
            confirmDeleteCategory(category)
        }
        binding.rvAdminCategories.adapter = adapter
    }

    private fun loadCategoriesFromApi() {
        binding.progressBarCategories.visibility = View.VISIBLE
        binding.txtEmptyCategories.visibility = View.GONE

        val queue = Volley.newRequestQueue(this)
        val url = GlobalData.BASE_URL + "get_categories.php"

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            { response ->
                binding.progressBarCategories.visibility = View.GONE
                Log.d("ManageCategory", "Load Response: $response")

                try {
                    val jsonResponse = JSONObject(response)
                    if (jsonResponse.getString("result") == "success") {
                        val dataArray = jsonResponse.getJSONArray("data")
                        categories.clear()

                        for (i in 0 until dataArray.length()) {
                            val obj = dataArray.getJSONObject(i)
                            categories.add(
                                Category(
                                    id = obj.getInt("id"),
                                    name = obj.getString("name"),
                                    description = obj.optString("description", ""),
                                    iconUrl = obj.optString("icon_url", "")
                                )
                            )
                        }

                        adapter.notifyDataSetChanged()

                        if (categories.isEmpty()) {
                            binding.txtEmptyCategories.visibility = View.VISIBLE
                        } else {
                            binding.txtEmptyCategories.visibility = View.GONE
                        }
                    }
                } catch (e: Exception) {
                    Log.e("ManageCategory", "JSON Error: ${e.message}")
                    Toast.makeText(this, "Format data kategori tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                binding.progressBarCategories.visibility = View.GONE
                Log.e("ManageCategory", "Volley Error: ${error.message}")
                Toast.makeText(this, "Gagal memuat daftar kategori", Toast.LENGTH_SHORT).show()
            }
        )

        queue.add(stringRequest)
    }

    private fun validateAndAddCategory() {
        val name = binding.txtCategoryName.text.toString().trim()
        val description = binding.txtCategoryDesc.text.toString().trim()
        val iconUrl = binding.txtCategoryIconUrl.text.toString().trim()

        if (name.isEmpty()) {
            binding.layoutCategoryName.error = "Nama kategori wajib diisi"
            return
        } else {
            binding.layoutCategoryName.error = null
        }

        if (description.isEmpty()) {
            binding.layoutCategoryDesc.error = "Deskripsi kategori wajib diisi"
            return
        } else {
            binding.layoutCategoryDesc.error = null
        }

        addCategoryToApi(name, description, iconUrl)
    }

    private fun addCategoryToApi(name: String, description: String, iconUrl: String) {
        binding.progressBarAddCategory.visibility = View.VISIBLE
        binding.btnAddCategory.isEnabled = false

        val queue = Volley.newRequestQueue(this)
        val url = GlobalData.BASE_URL + "add_category.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                binding.progressBarAddCategory.visibility = View.GONE
                binding.btnAddCategory.isEnabled = true
                Log.d("ManageCategory", "Add Response: $response")

                try {
                    val jsonResponse = JSONObject(response)
                    val message = jsonResponse.optString("message", "Selesai")

                    if (jsonResponse.getString("result") == "success") {
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                        binding.txtCategoryName.text?.clear()
                        binding.txtCategoryDesc.text?.clear()
                        binding.txtCategoryIconUrl.text?.clear()
                        loadCategoriesFromApi()
                    } else {
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Log.e("ManageCategory", "Add JSON Error: ${e.message}")
                    Toast.makeText(this, "Format data server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                binding.progressBarAddCategory.visibility = View.GONE
                binding.btnAddCategory.isEnabled = true
                Log.e("ManageCategory", "Add Volley Error: ${error.message}")
                Toast.makeText(this, "Gagal terhubung ke server. Pastikan XAMPP aktif.", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["name"] = name
                params["description"] = description
                params["icon_url"] = iconUrl
                return params
            }
        }

        queue.add(stringRequest)
    }

    private fun confirmDeleteCategory(category: Category) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Kategori?")
            .setMessage("Apakah Anda yakin ingin menghapus kategori \"${category.name}\"?\n\nSemua soal dan riwayat skor pada kategori ini juga akan terhapus.")
            .setPositiveButton("Ya, Hapus") { _, _ ->
                deleteCategoryFromApi(category.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteCategoryFromApi(categoryId: Int) {
        binding.progressBarCategories.visibility = View.VISIBLE

        val queue = Volley.newRequestQueue(this)
        val url = GlobalData.BASE_URL + "delete_category.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                binding.progressBarCategories.visibility = View.GONE
                Log.d("ManageCategory", "Delete Response: $response")

                try {
                    val jsonResponse = JSONObject(response)
                    val message = jsonResponse.optString("message", "Selesai")

                    if (jsonResponse.getString("result") == "success") {
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                        loadCategoriesFromApi()
                    } else {
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Log.e("ManageCategory", "Delete JSON Error: ${e.message}")
                    Toast.makeText(this, "Format data server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                binding.progressBarCategories.visibility = View.GONE
                Log.e("ManageCategory", "Delete Volley Error: ${error.message}")
                Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = categoryId.toString()
                return params
            }
        }

        queue.add(stringRequest)
    }
}
