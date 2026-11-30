package com.queueless.college.ui.auth

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.queueless.college.databinding.ItemOnboardingPageBinding

data class OnboardingPage(
    val badge: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val descRes: Int,
    @param:DrawableRes val iconRes: Int,
    @param:ColorRes val containerBgRes: Int,
    @param:ColorRes val iconTintRes: Int
)

class OnboardingAdapter(
    private val pages: List<OnboardingPage>
) : RecyclerView.Adapter<OnboardingAdapter.PageViewHolder>() {

    inner class PageViewHolder(
        private val binding: ItemOnboardingPageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(page: OnboardingPage) {
            val ctx = binding.root.context
            binding.tvModulePill.text = page.badge
            binding.tvOnboardingTitle.setText(page.titleRes)
            binding.tvOnboardingDesc.setText(page.descRes)
            binding.ivOnboardingIcon.setImageResource(page.iconRes)
            binding.ivOnboardingIcon.setColorFilter(
                ContextCompat.getColor(ctx, page.iconTintRes)
            )
            binding.cardIllustration.setCardBackgroundColor(
                ContextCompat.getColor(ctx, page.containerBgRes)
            )
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val binding = ItemOnboardingPageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        holder.bind(pages[position])
    }

    override fun getItemCount(): Int = pages.size
}
