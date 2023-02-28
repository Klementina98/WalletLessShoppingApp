package com.example.walletless.domain

interface LoyaltyCardRepository {
    suspend fun getCards()
}