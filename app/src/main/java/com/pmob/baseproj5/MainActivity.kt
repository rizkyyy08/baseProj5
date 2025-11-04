package com.pmob.baseproj5

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.pmob.baseproj5.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: DatabaseBarang
    private lateinit var dao: BarangDao
    private lateinit var barangAdapter: BarangAdapter
    private lateinit var storyAdapter: StoryAdapter

    private var storiesSet = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = DatabaseBarang.getDatabase(this)
        dao = database.barangDao()

        setupStoryRecyclerView()
        setupPostRecyclerView()

        dao.getAllBarang().observe(this) { barangs ->
            // The main post feed is always updated
            barangAdapter.submitList(barangs)


            if (!storiesSet && barangs.isNotEmpty()) {
                storyAdapter.submitList(barangs.distinctBy { it.username })
                storiesSet = true
            }


            if (barangs.isEmpty()) {
                addInitialPosts()
            }
        }

        binding.fabAddPost.setOnClickListener {
            showAddEditDialog(null)
        }
    }

    private fun setupStoryRecyclerView() {
        storyAdapter = StoryAdapter()
        binding.rvStories.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = storyAdapter
        }
    }

    private fun setupPostRecyclerView() {
        barangAdapter = BarangAdapter(
            onEditClick = { barang ->
                showAddEditDialog(barang)
            },
            onDeleteClick = { barang ->
                showDeleteConfirmationDialog(barang)
            }
        )
        binding.rvPosts.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = barangAdapter
        }
    }

    private fun addInitialPosts() {
        lifecycleScope.launch(Dispatchers.IO) {
            val initialPosts = listOf(
                Barang(username = "intan_dwi", caption = "Liburan ke pantai 🌊", image = "https://i.imgur.com/r33q6x5.jpeg", profilePic = "https://i.pravatar.cc/150?u=intan_dwi"),
                Barang(username = "rubi_community", caption = "Edukasi anak SD 💚", image = "https://i.imgur.com/C5Gj2sD.jpeg", profilePic = "https://i.pravatar.cc/150?u=rubi_community"),
                Barang(username = "minda_04", caption = "Hari yang menyenangkan! ☀️", image = "https://i.imgur.com/k6K4g3K.jpeg", profilePic = "https://i.pravatar.cc/150?u=minda_04")
            )
            initialPosts.forEach { dao.insertBarang(it) }
        }
    }

    private fun showAddEditDialog(barang: Barang?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_post, null)
        val etUsername = dialogView.findViewById<EditText>(R.id.etUsername)
        val etCaption = dialogView.findViewById<EditText>(R.id.etCaption)
        val etImageUrl = dialogView.findViewById<EditText>(R.id.etImageUrl)
        val ivPreview = dialogView.findViewById<ImageView>(R.id.ivPreview)

        val title = if (barang == null) "Tambah Post Baru" else "Edit Post"

        barang?.let {
            etUsername.setText(it.username)
            etCaption.setText(it.caption)
            etImageUrl.setText(it.image)
            ivPreview.load(it.image)
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setView(dialogView)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val username = etUsername.text.toString().trim()
                val caption = etCaption.text.toString().trim()
                val imageUrl = etImageUrl.text.toString().trim()

                if (username.isBlank() || imageUrl.isBlank()) {
                    Toast.makeText(this, "Username dan URL Gambar tidak boleh kosong", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                lifecycleScope.launch(Dispatchers.IO) {
                    val newBarang = barang?.copy(username = username, caption = caption, image = imageUrl) 
                        ?: Barang(username = username, caption = caption, image = imageUrl, profilePic = "https://i.pravatar.cc/150?u=default") // Using a reliable default profile pic
                    
                    if (barang == null) {
                        dao.insertBarang(newBarang)
                    } else {
                        dao.updateBarang(newBarang)
                    }
                }
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun showDeleteConfirmationDialog(barang: Barang) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Post")
            .setMessage("Apakah Anda yakin ingin menghapus post ini?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    dao.deleteBarang(barang)
                }
            }
            .show()
    }
}