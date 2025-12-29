package com.example.filemanagementapplication

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.view.ContextMenu
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.filemanagementapplication.databinding.ActivityMainBinding
import java.io.File
import java.io.FileInputStream
import android.graphics.BitmapFactory
import android.widget.ImageView

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: FileAdapter

    private var currentPath: File = Environment.getExternalStorageDirectory()
    private var fileList: MutableList<File> = mutableListOf()

    private var sourceFileToCopy: File? = null

    private var selectedFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        setupRecyclerView()

        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (currentPath.absolutePath != Environment.getExternalStorageDirectory().absolutePath) {
                    val parent = currentPath.parentFile
                    if (parent != null && parent.canRead()) {
                        loadFiles(parent)
                    } else {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        checkPermissionAndLoadFiles()
    }

    // config RecyclerView
    private fun setupRecyclerView() {
        adapter = FileAdapter(emptyList(),
            onItemClick = { file ->
                if (file.isDirectory) {
                    loadFiles(file)
                } else {
                    openFileContent(file)
                }
            },
            onItemLongClick = { file, _ ->
                selectedFile = file
            }
        )
        binding.recyclerViewFiles.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewFiles.adapter = adapter

        registerForContextMenu(binding.recyclerViewFiles)
    }

    // check role
    private fun checkPermissionAndLoadFiles() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
                Toast.makeText(this, "Vui lòng cấp quyền quản lý file!", Toast.LENGTH_LONG).show()
            } else {
                loadFiles(currentPath)
            }
        } else {
            loadFiles(currentPath)
        }
    }

    private fun loadFiles(directory: File) {
        currentPath = directory
        binding.tvCurrentPath.text = directory.absolutePath

        val files = directory.listFiles()
        if (files != null) {
            fileList = files.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() })).toMutableList()
            adapter.updateData(fileList)
        } else {
            Toast.makeText(this, "Không thể đọc thư mục này", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.option_menu, menu)

        val pasteItem = menu?.findItem(R.id.action_paste)
        pasteItem?.isVisible = sourceFileToCopy != null

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_create_folder -> {
                showCreateDialog(isFolder = true)
                true
            }
            R.id.action_create_file -> {
                showCreateDialog(isFolder = false)
                true
            }
            R.id.action_paste -> {
                pasteFile()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // handle Context Menu (Sửa, Xóa, Copy)
    override fun onCreateContextMenu(menu: ContextMenu?, v: View?, menuInfo: ContextMenu.ContextMenuInfo?) {
        super.onCreateContextMenu(menu, v, menuInfo)
        menuInflater.inflate(R.menu.context_menu, menu)

        if (selectedFile?.isDirectory == true) {
            menu?.findItem(R.id.action_copy)?.isVisible = false
        }
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        val file = selectedFile ?: return false
        return when (item.itemId) {
            R.id.action_rename -> {
                showRenameDialog(file)
                true
            }
            R.id.action_delete -> {
                showDeleteConfirmDialog(file)
                true
            }
            R.id.action_copy -> {
                sourceFileToCopy = file
                Toast.makeText(this, "Đã chọn file để copy. Hãy đến thư mục đích và chọn Paste", Toast.LENGTH_LONG).show()
                invalidateOptionsMenu() // show button Paste
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }

    // view file
    private fun openFileContent(file: File) {
        val name = file.name.lowercase()
        if (name.endsWith(".txt")) {
            try {
                val text = FileInputStream(file).bufferedReader().use { it.readText() }
                // show dialog contain text
                val scrollView = ScrollView(this)
                val textView = TextView(this)
                textView.text = text
                textView.setPadding(30, 30, 30, 30)
                scrollView.addView(textView)

                AlertDialog.Builder(this)
                    .setTitle(file.name)
                    .setView(scrollView)
                    .setPositiveButton("Đóng", null)
                    .show()
            } catch (e: Exception) {
                Toast.makeText(this, "Lỗi đọc file text", Toast.LENGTH_SHORT).show()
            }
        } else if (name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".bmp")) {
            try {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                val imageView = ImageView(this)
                imageView.setImageBitmap(bitmap)

                AlertDialog.Builder(this)
                    .setTitle(file.name)
                    .setView(imageView)
                    .setPositiveButton("Đóng", null)
                    .show()
            } catch (e: Exception) {
                Toast.makeText(this, "Lỗi đọc file ảnh", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Định dạng file không hỗ trợ xem", Toast.LENGTH_SHORT).show()
        }
    }

    // create new folder/ file
    private fun showCreateDialog(isFolder: Boolean) {
        val input = EditText(this)
        input.hint = if (isFolder) "Tên thư mục" else "Tên file (vd: note.txt)"

        AlertDialog.Builder(this)
            .setTitle(if (isFolder) "Tạo Thư Mục Mới" else "Tạo File Mới")
            .setView(input)
            .setPositiveButton("Tạo") { _, _ ->
                val name = input.text.toString()
                if (name.isNotEmpty()) {
                    val newFile = File(currentPath, name)
                    val success = if (isFolder) newFile.mkdir() else newFile.createNewFile()

                    if (success) {
                        loadFiles(currentPath)
                        Toast.makeText(this, "Tạo thành công", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Tạo thất bại (có thể trùng tên)", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    // rename
    private fun showRenameDialog(file: File) {
        val input = EditText(this)
        input.setText(file.name)

        AlertDialog.Builder(this)
            .setTitle("Đổi tên")
            .setView(input)
            .setPositiveButton("OK") { _, _ ->
                val newName = input.text.toString()
                if (newName.isNotEmpty()) {
                    val newFile = File(currentPath, newName)
                    if (file.renameTo(newFile)) {
                        loadFiles(currentPath)
                        Toast.makeText(this, "Đổi tên thành công", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Đổi tên thất bại", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    // delete file/folder
    private fun showDeleteConfirmDialog(file: File) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc muốn xóa '${file.name}'?")
            .setPositiveButton("Xóa") { _, _ ->
                val success = if (file.isDirectory) file.deleteRecursively() else file.delete()
                if (success) {
                    loadFiles(currentPath)
                    Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Xóa thất bại", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    // paste file (copy)
    private fun pasteFile() {
        val source = sourceFileToCopy ?: return
        val destination = File(currentPath, source.name)

        try {
            val success = source.copyRecursively(destination, overwrite = true)

            if (success) {
                loadFiles(currentPath)
                Toast.makeText(this, "Sao chép thành công", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Sao chép thất bại", Toast.LENGTH_SHORT).show()
            }

            sourceFileToCopy = null
            invalidateOptionsMenu() // hide button paste
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}