package com.mindmatrix.hallisanthe.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.mindmatrix.hallisanthe.data.AppDatabase
import com.mindmatrix.hallisanthe.data.Product
import com.mindmatrix.hallisanthe.databinding.FragmentUploadBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class UploadFragment : Fragment() {
    private var _binding: FragmentUploadBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedImageUri = result.data?.data
            Glide.with(this).load(selectedImageUri).into(binding.ivProductPhoto)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUploadBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSelectPhoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImage.launch(intent)
        }

        binding.btnAiGenerate.setOnClickListener {
            val name = binding.etProductName.text.toString()
            if (name.isBlank()) {
                Toast.makeText(context, "Enter product name first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // Mock AI Generation
            val description = "Handcrafted with love, this $name represents the rich cultural heritage of our village. Made using traditional methods and natural materials, it's perfect for your home or as a meaningful gift."
            binding.etDescription.setText(description)
        }

        binding.btnUpload.setOnClickListener {
            val name = binding.etProductName.text.toString()
            val description = binding.etDescription.text.toString()
            val priceStr = binding.etPrice.text.toString()
            val stockStr = binding.etStock.text.toString()
            val category = binding.etCategory.text.toString()
            val phone = binding.etPhone.text.toString()
            val location = binding.etLocation.text.toString()

            if (name.isBlank() || priceStr.isBlank() || category.isBlank() || selectedImageUri == null) {
                Toast.makeText(context, "Please fill required fields and select an image", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = priceStr.toDoubleOrNull() ?: 0.0
            val stock = stockStr.toIntOrNull() ?: 1

            lifecycleScope.launch(Dispatchers.IO) {
                val imageFile = File(requireContext().filesDir, "img_${System.currentTimeMillis()}.jpg")
                val inputStream = requireContext().contentResolver.openInputStream(selectedImageUri!!)
                val outputStream = FileOutputStream(imageFile)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()

                val product = Product(
                    name = name,
                    description = description,
                    price = price,
                    category = category,
                    imagePath = imageFile.absolutePath,
                    stockQuantity = stock,
                    sellerPhone = if (phone.isNotBlank()) phone else "1234567890",
                    villageLocation = if (location.isNotBlank()) location else "Rural Karnataka"
                )
                
                AppDatabase.getDatabase(requireContext()).productDao().insertProduct(product)
                
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Product Uploaded Successfully!", Toast.LENGTH_SHORT).show()
                    clearFields()
                }
            }
        }
    }

    private fun clearFields() {
        binding.etProductName.text?.clear()
        binding.etDescription.text?.clear()
        binding.etPrice.text?.clear()
        binding.etStock.text?.clear()
        binding.etCategory.text?.clear()
        binding.etPhone.text?.clear()
        binding.etLocation.text?.clear()
        binding.ivProductPhoto.setImageResource(android.R.drawable.ic_menu_camera)
        selectedImageUri = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
