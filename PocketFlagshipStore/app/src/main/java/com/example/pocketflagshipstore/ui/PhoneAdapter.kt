package com.example.pocketflagshipstore.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.model.LazyHeaders
import com.example.pocketflagshipstore.R
import com.example.pocketflagshipstore.databinding.ItemPhoneCardBinding
import com.example.pocketflagshipstore.model.PhoneProduct

class PhoneAdapter(
    private var phoneList: List<PhoneProduct>,
    private val onDetailClick: (PhoneProduct) -> Unit,
    private val onAddToCartClick: (PhoneProduct) -> Unit
) : RecyclerView.Adapter<PhoneAdapter.PhoneViewHolder>() {

    inner class PhoneViewHolder(val binding: ItemPhoneCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhoneViewHolder {
        val binding = ItemPhoneCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PhoneViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PhoneViewHolder, position: Int) {
        val product = phoneList[position]
        with(holder.binding) {
            tvBrandBadge.text = product.brand
            tvModelName.text = product.modelName
            tvSpecsSnippet.text = "${product.display.take(22)}... | ${product.camera.take(18)}..."
            tvRating.text = "★ ${product.rating}"
            tvPrice.text = product.priceDisplay

            // Load Phone Image via Glide with User-Agent header and fallback
            val glideUrl = GlideUrl(
                product.imageUrl,
                LazyHeaders.Builder()
                    .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .build()
            )

            Glide.with(imgPhone.context)
                .load(glideUrl)
                .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(imgPhone)

            btnViewDetail.setOnClickListener { onDetailClick(product) }
            btnAddToCart.setOnClickListener {
                it.startAnimation(AnimationUtils.loadAnimation(it.context, R.anim.bounce))
                onAddToCartClick(product)
            }
            root.setOnClickListener { onDetailClick(product) }
        }
    }

    override fun getItemCount(): Int = phoneList.size

    fun updateData(newList: List<PhoneProduct>) {
        phoneList = newList
        notifyDataSetChanged()
    }
}
