package com.example.proj3

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    private val _sales = MutableStateFlow<List<Sale>>(emptyList())
    val sales: StateFlow<List<Sale>> = _sales.asStateFlow()

    init {
        fetchSales()
    }

    fun fetchSales() {
        viewModelScope.launch {
            val sales = RetrofitClient.instance.getSales()
                .filter { it.produkt != null && it.produkt.isNotBlank() }
                .mapIndexed { index, sale ->
                    sale.copy(id = index)
                }
            _sales.value = sales
        }
    }

    fun addSale(sale: Sale, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val gson = com.google.gson.Gson()
                val saleJson = gson.toJson(sale)
                Log.d("API_BODY", "Wysyłany JSON: $saleJson")

                val response = RetrofitClient.instance.addSale(sale)
                Log.d("API_RESPONSE", "Code: ${response.code()}, Body: ${response.body()}")

                if (response.isSuccessful) {
                    fetchSales()
                    onComplete(true)
                } else {
                    onComplete(false)
                }
            } catch (e: Exception) {
                Log.e("API_ERROR", "Error: ${e.message}", e)
                onComplete(false)
            }
        }
    }


    fun updateSale(id: Int, sale: Sale, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val response = RetrofitClient.instance.updateSale(id, sale)
            if (response.isSuccessful) {
                fetchSales()
                onComplete(true)
            }
        }
    }

    fun deleteSale(id: Int) {
        viewModelScope.launch {
            val response = RetrofitClient.instance.deleteSale(id)
            if (response.isSuccessful) {
                fetchSales()
            }
        }
    }
}