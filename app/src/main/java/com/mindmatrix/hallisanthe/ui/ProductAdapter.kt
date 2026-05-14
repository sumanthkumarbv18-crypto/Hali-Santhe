package com.mindmatrix.hallisanthe.ui

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.mindmatrix.hallisanthe.data.Product
import com.mindmatrix.hallisanthe.databinding.ItemProductBinding
import java.io.File

class ProductAdapter(private val onProductClick: (Product) -> Unit) :
    RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private var products = emptyList<Product>()

    class ProductViewHolder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val current = products[position]
        holder.binding.tvProductName.text = current.name
        holder.binding.tvPrice.text = "₹ ${current.price.toInt()}"
        holder.binding.tvCategory.text = current.category

        val context = holder.itemView.context
        val glide = Glide.with(context)

        when {
            // android.resource:// URI (bundled drawable)
            current.imagePath.startsWith("android.resource://") -> {
                glide.load(Uri.parse(current.imagePath))
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .into(holder.binding.ivProduct)
            }
            // Regular file path from camera/gallery
            current.imagePath.isNotBlank() -> {
                glide.load(File(current.imagePath))
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .into(holder.binding.ivProduct)
            }
            // No image - load placeholder
            else -> {
                glide.load(android.R.drawable.ic_menu_gallery)
                    .into(holder.binding.ivProduct)
            }
        }

        holder.itemView.setOnClickListener {
            onProductClick(current)
        }
    }

    override fun getItemCount() = products.size

    fun setData(newProducts: List<Product>) {
        this.products = newProducts
        notifyDataSetChanged()
    }
}
