package com.example.proj3

data class Sale(
    val id: Int = 0,
    val produkt: String,
    val opis: String,
    val cena: Int,
    val sprzedaje: String,
    val haslo: String? = "",
    val wystawiono: String = "",
    val kupuje: String? = "",
    val oferta: Int = 0,
    val oferowano: String? = "",
    val sprzedano: String? = "",
    val aktywne: Boolean = true,
)


