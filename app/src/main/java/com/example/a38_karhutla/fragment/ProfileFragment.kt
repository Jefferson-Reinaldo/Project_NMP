package com.example.a38_karhutla.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.a38_karhutla.LoginActivity
import com.example.a38_karhutla.databinding.FragmentProfileBinding
import com.example.a38_karhutla.util.GlobalData
import org.json.JSONObject

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        displayUserProfile()

        // Tombol Logout dengan konfirmasi AlertDialog
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Keluar")
                .setMessage("Apakah Anda yakin ingin keluar dari akun ini?")
                .setPositiveButton("Ya, Keluar") { _, _ ->
                    performLogout()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        displayUserProfile()
    }

    private fun displayUserProfile() {
        val user = GlobalData.currentUser
        if (user != null) {
            binding.txtProfileName.text = user.name
            binding.txtProfileUsername.text = "@${user.username} • ${user.role.replaceFirstChar { it.uppercase() }}"
            binding.txtAccountRole.text = "${user.role.replaceFirstChar { it.uppercase() }} Aktif"

            // Baca skor tertinggi lokal dari SharedPreferences
            val prefs = requireContext().getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE)
            val userKey = "key_high_score_${user.id}"
            val localHighScore = maxOf(prefs.getInt(userKey, 0), prefs.getInt("key_high_score", 0))
            binding.txtHighScoreValue.text = "$localHighScore Poin"

            // Sinkronisasi dengan riwayat ujian user dari database server
            syncHighScoreFromServer(user.id, localHighScore)
        }
    }

    private fun syncHighScoreFromServer(userId: Int, localHighScore: Int) {
        val queue = Volley.newRequestQueue(requireContext())
        val url = "${GlobalData.BASE_URL}get_leaderboard.php?user_id=$userId"

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            { response ->
                _binding?.let {
                    try {
                        val jsonResponse = JSONObject(response)
                        if (jsonResponse.getString("result") == "success") {
                            val dataArray = jsonResponse.getJSONArray("data")
                            var highestScore = localHighScore

                            for (i in 0 until dataArray.length()) {
                                val item = dataArray.getJSONObject(i)
                                val score = item.getInt("score")
                                if (score > highestScore) {
                                    highestScore = score
                                }
                            }

                            // Simpan skor tertinggi yang diperbarui ke SharedPreferences
                            val prefs = requireContext().getSharedPreferences(
                                LoginActivity.PREFS_NAME,
                                Context.MODE_PRIVATE
                            )
                            prefs.edit()
                                .putInt("key_high_score_${userId}", highestScore)
                                .putInt("key_high_score", highestScore)
                                .apply()

                            binding.txtHighScoreValue.text = "$highestScore Poin"
                        }
                    } catch (e: Exception) {
                        Log.e("ProfileFragment", "Error sync high score: ${e.message}")
                    }
                }
            },
            { error ->
                Log.e("ProfileFragment", "Volley Error sync high score: ${error.message}")
            }
        )

        queue.add(stringRequest)
    }

    private fun performLogout() {
        // Hapus hanya sesi login user agar preferensi skor tidak terhapus
        val prefs = requireContext().getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .remove(LoginActivity.KEY_IS_LOGGED_IN)
            .remove(LoginActivity.KEY_USER_ID)
            .remove(LoginActivity.KEY_USERNAME)
            .remove(LoginActivity.KEY_NAME)
            .remove(LoginActivity.KEY_ROLE)
            .apply()

        GlobalData.currentUser = null
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = ProfileFragment()
    }
}
