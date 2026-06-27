package com.quarz.appjetpackcompose.Constants

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryIcon(
    val name: String,
    val icon: ImageVector
)

object CategoryConstants {
    val categoryIcons = listOf(
        CategoryIcon("home", Icons.Default.Home),
        CategoryIcon("apartment", Icons.Default.Apartment),
        CategoryIcon("business", Icons.Default.Business),
        CategoryIcon("shopping_cart", Icons.Default.ShoppingCart),
        CategoryIcon("local_mall", Icons.Default.LocalMall),
        CategoryIcon("store", Icons.Default.Store),
        CategoryIcon("storefront", Icons.Default.Storefront),
        CategoryIcon("restaurant", Icons.Default.Restaurant),
        CategoryIcon("fastfood", Icons.Default.Fastfood),
        CategoryIcon("local_cafe", Icons.Default.LocalCafe),
        CategoryIcon("local_bar", Icons.Default.LocalBar),
        CategoryIcon("local_pizza", Icons.Default.LocalPizza),
        CategoryIcon("cake", Icons.Default.Cake),
        CategoryIcon("icecream", Icons.Default.Icecream),
        CategoryIcon("grocery_store", Icons.Default.LocalGroceryStore),
        CategoryIcon("car", Icons.Default.DirectionsCar),
        CategoryIcon("taxi", Icons.Default.LocalTaxi),
        CategoryIcon("bus", Icons.Default.DirectionsBus),
        CategoryIcon("train", Icons.Default.Train),
        CategoryIcon("flight", Icons.Default.Flight),
        CategoryIcon("gas_station", Icons.Default.LocalGasStation),
        CategoryIcon("bike", Icons.Default.DirectionsBike),
        CategoryIcon("motorcycle", Icons.Default.TwoWheeler),
        CategoryIcon("hospital", Icons.Default.LocalHospital),
        CategoryIcon("pharmacy", Icons.Default.LocalPharmacy),
        CategoryIcon("medical", Icons.Default.MedicalServices),
        CategoryIcon("health", Icons.Default.Healing),
        CategoryIcon("fitness", Icons.Default.FitnessCenter),
        CategoryIcon("school", Icons.Default.School),
        CategoryIcon("book", Icons.Default.MenuBook),
        CategoryIcon("work", Icons.Default.Work),
        CategoryIcon("money", Icons.Default.AttachMoney),
        CategoryIcon("bank", Icons.Default.AccountBalance),
        CategoryIcon("wallet", Icons.Default.AccountBalanceWallet),
        CategoryIcon("credit_card", Icons.Default.CreditCard),
        CategoryIcon("savings", Icons.Default.Savings),
        CategoryIcon("payments", Icons.Default.Payments),
        CategoryIcon("receipt", Icons.Default.Receipt),
        CategoryIcon("receipt_long", Icons.Default.ReceiptLong),
        CategoryIcon("donation", Icons.Default.VolunteerActivism),
        CategoryIcon("gift", Icons.Default.CardGiftcard),
        CategoryIcon("pets", Icons.Default.Pets),
        CategoryIcon("soccer", Icons.Default.SportsSoccer),
        CategoryIcon("games", Icons.Default.SportsEsports),
        CategoryIcon("movie", Icons.Default.Movie),
        CategoryIcon("music", Icons.Default.MusicNote),
        CategoryIcon("camera", Icons.Default.PhotoCamera),
        CategoryIcon("laptop", Icons.Default.Laptop),
        CategoryIcon("phone", Icons.Default.PhoneAndroid),
        CategoryIcon("wifi", Icons.Default.Wifi),
        CategoryIcon("build", Icons.Default.Build),
        CategoryIcon("tools", Icons.Default.Handyman),
        CategoryIcon("cleaning", Icons.Default.CleaningServices),
        CategoryIcon("clothes", Icons.Default.Checkroom),
        CategoryIcon("laundry", Icons.Default.LocalLaundryService),
        CategoryIcon("flower", Icons.Default.LocalFlorist),
        CategoryIcon("park", Icons.Default.Park),
        CategoryIcon("beach", Icons.Default.BeachAccess),
        CategoryIcon("hotel", Icons.Default.Hotel),
        CategoryIcon("more", Icons.Default.MoreHoriz)
    )

    /*


        val categoryIcons: Map<String, ImageVector> = mapOf(
            "Comida" to Icons.Default.Fastfood,
            "Ropa" to Icons.Default.Checkroom,
            "Transporte" to Icons.Default.DirectionsCar,
            "Compras" to Icons.Default.ShoppingCart,
            "Pagos" to Icons.Default.Payments,
            "Ofrenda" to Icons.Default.VolunteerActivism
        )

        val categories = categoryIcons.keys.toList()
         */
}