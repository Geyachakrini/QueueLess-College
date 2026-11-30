package com.queueless.college.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.queueless.college.R
import com.queueless.college.databinding.FragmentOnboardingBinding

class OnboardingFragment : Fragment() {

    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()

    private val pages = listOf(
        OnboardingPage(
            badge = "ADMINISTRATION",
            titleRes = R.string.onboarding_title_1,
            descRes = R.string.onboarding_desc_1,
            iconRes = R.drawable.ic_module_admin,
            containerBgRes = R.color.ql_admin_tint_bg,
            iconTintRes = R.color.ql_admin_accent
        ),
        OnboardingPage(
            badge = "SMART CANTEEN",
            titleRes = R.string.onboarding_title_2,
            descRes = R.string.onboarding_desc_2,
            iconRes = R.drawable.ic_module_canteen,
            containerBgRes = R.color.ql_canteen_tint_bg,
            iconTintRes = R.color.ql_canteen_accent
        ),
        OnboardingPage(
            badge = "DIGITAL LIBRARY",
            titleRes = R.string.onboarding_title_3,
            descRes = R.string.onboarding_desc_3,
            iconRes = R.drawable.ic_module_library,
            containerBgRes = R.color.ql_library_tint_bg,
            iconTintRes = R.color.ql_library_accent
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.viewPagerOnboarding.adapter = OnboardingAdapter(pages)
        setupIndicators(0)

        binding.viewPagerOnboarding.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    setupIndicators(position)
                    val isLast = position == pages.lastIndex
                    binding.btnOnboardingNext.setText(
                        if (isLast) R.string.onboarding_get_started else R.string.onboarding_next
                    )
                }
            }
        )

        binding.btnSkip.setOnClickListener { completeOnboarding() }

        binding.btnOnboardingNext.setOnClickListener {
            val current = binding.viewPagerOnboarding.currentItem
            if (current < pages.lastIndex) {
                binding.viewPagerOnboarding.currentItem = current + 1
            } else {
                completeOnboarding()
            }
        }
    }

    private fun setupIndicators(activeIndex: Int) {
        val ctx = requireContext()
        binding.layoutIndicators.removeAllViews()
        pages.indices.forEach { index ->
            val dot = ImageView(ctx).apply {
                val width = if (index == activeIndex) 28 else 10
                val params = LinearLayout.LayoutParams(
                    (width * resources.displayMetrics.density).toInt(),
                    (10 * resources.displayMetrics.density).toInt()
                ).apply {
                    marginStart = 6
                    marginEnd = 6
                }
                layoutParams = params
                setBackgroundColor(
                    ContextCompat.getColor(
                        ctx,
                        if (index == activeIndex) R.color.ql_teal_500 else R.color.ql_outline
                    )
                )
            }
            binding.layoutIndicators.addView(dot)
        }
    }

    private fun completeOnboarding() {
        authViewModel.markOnboardingCompleted()
        findNavController().navigate(R.id.action_onboarding_to_login)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
