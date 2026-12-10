package com.example.cryptowatch

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val repository = CryptoRepository()

    private val _currentPrice = MutableLiveData<String>()
    val currentPrice: LiveData<String> = _currentPrice

    private val _priceHistory = MutableLiveData<MutableList<String>>(mutableListOf())
    val priceHistory: LiveData<MutableList<String>> = _priceHistory

    fun fetchAndSavePrice(cryptoSymbol: String, fiatSymbol: String) {
        viewModelScope.launch {
            _currentPrice.value = "Загрузка..."
            val result = repository.fetchConvertedPrice(cryptoSymbol, fiatSymbol)

            result.onSuccess { data ->
                val displayString = "${data.symbol}: ${data.convertedPrice}"
                _currentPrice.value = displayString

                val history = _priceHistory.value ?: mutableListOf()
                history.add(displayString)
                _priceHistory.value = history
            }.onFailure { e ->
                _currentPrice.value = "Ошибка: ${e.message}"
            }
        }
    }
}