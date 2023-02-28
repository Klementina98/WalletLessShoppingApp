package com.example.walletless.presentation.loyaltyCard

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoyaltyCardFragment : Fragment() {

    lateinit var loyaltyCardsViewModel: LoyaltyCardViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

    }
}