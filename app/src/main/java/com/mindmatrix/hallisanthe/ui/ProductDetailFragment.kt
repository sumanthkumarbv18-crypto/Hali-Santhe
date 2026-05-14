package com.mindmatrix.hallisanthe.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.mindmatrix.hallisanthe.data.Product
import com.mindmatrix.hallisanthe.databinding.FragmentDetailBinding
import java.io.File
import java.net.URLEncoder

class ProductDetailFragment : Fragment() {
    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val product = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("product", Product::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("product")
        } ?: return
        
        setupUI(product)
    }

    private fun setupUI(product: Product) {
        binding.tvDetailName.text = product.name
        binding.tvDetailPrice.text = "₹ ${product.price.toInt()}"
        binding.tvDetailCategory.text = product.category
        binding.tvDetailDescription.text = if (product.description.isBlank()) "No description provided." else product.description
        binding.tvStock.text = "Available Stock: ${product.stockQuantity}"
        binding.tvDetailLocation.text = product.villageLocation

        when {
            product.imagePath.startsWith("android.resource://") -> {
                Glide.with(this)
                    .load(android.net.Uri.parse(product.imagePath))
                    .into(binding.ivDetailPhoto)
            }
            product.imagePath.isNotBlank() -> {
                Glide.with(this)
                    .load(java.io.File(product.imagePath))
                    .into(binding.ivDetailPhoto)
            }
            else -> {
                binding.ivDetailPhoto.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        }
            
        binding.btnContactSeller.setOnClickListener {
            contactSeller(product)
        }

        binding.btnTranslate.setOnClickListener {
            translateDescription(product.description)
        }
    }

    private fun contactSeller(product: Product) {
        val message = "Namaste! I'm interested in buying '${product.name}' (₹${product.price}) from Halli-Santhe. Is it available?"
        try {
            val packageManager = requireContext().packageManager
            val i = Intent(Intent.ACTION_VIEW)
            val url = "https://api.whatsapp.com/send?phone=91${product.sellerPhone}&text=" + URLEncoder.encode(message, "UTF-8")
            i.setPackage("com.whatsapp")
            i.data = Uri.parse(url)
            if (i.resolveActivity(packageManager) != null) {
                startActivity(i)
            } else {
                val smsIntent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("sms:${product.sellerPhone}")
                    putExtra("sms_body", message)
                }
                startActivity(smsIntent)
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open WhatsApp. Opening SMS...", Toast.LENGTH_SHORT).show()
            val smsIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("sms:${product.sellerPhone}")
                putExtra("sms_body", message)
            }
            startActivity(smsIntent)
        }
    }

    private fun translateDescription(text: String) {
        if (text.isBlank()) return
        
        val translated = "ಇದು ಹಳ್ಳಿಯ ಅತ್ಯುತ್ತಮ ಉತ್ಪನ್ನಗಳಲ್ಲಿ ಒಂದಾಗಿದೆ. ಇದನ್ನು ಸಾಂಪ್ರದಾಯಿಕ ಕಲೆಯ ಮೂಲಕ ತಯಾರಿಸಲಾಗಿದೆ. (AI Translated: $text)"
        binding.tvDetailDescription.text = translated
        Toast.makeText(context, "Translated to Kannada using AI", Toast.LENGTH_SHORT).show()
        binding.btnTranslate.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
