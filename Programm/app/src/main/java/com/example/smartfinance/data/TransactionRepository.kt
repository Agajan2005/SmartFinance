package com.example.smartfinance.data

import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val transactionDao: TransactionDao) {
    // Транзакции
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()
    val balance: Flow<Double?> = transactionDao.getBalance()

    suspend fun insert(transaction: Transaction) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun delete(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction)
    }

    // Подписки
    val allSubscriptions: Flow<List<Subscription>> = transactionDao.getAllSubscriptions()

    suspend fun insertSubscription(subscription: Subscription) {
        transactionDao.insertSubscription(subscription)
    }

    suspend fun deleteSubscription(subscription: Subscription) {
        transactionDao.deleteSubscription(subscription)
    }

    // Промокоды
    val allPromoCodes: Flow<List<PromoCode>> = transactionDao.getAllPromoCodes()

    suspend fun insertPromoCode(promoCode: PromoCode) {
        transactionDao.insertPromoCode(promoCode)
    }

    suspend fun deletePromoCode(promoCode: PromoCode) {
        transactionDao.deletePromoCode(promoCode)
    }
}