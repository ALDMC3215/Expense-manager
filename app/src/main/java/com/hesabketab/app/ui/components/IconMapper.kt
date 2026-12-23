package com.hesabketab.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

object IconMapper {
    fun getIcon(name: String): ImageVector = when (name) {
        "wallet" -> Icons.Rounded.AccountBalanceWallet
        "credit_card" -> Icons.Rounded.CreditCard
        "savings" -> Icons.Rounded.Savings
        "bank" -> Icons.Rounded.AccountBalance
        "restaurant" -> Icons.Rounded.Restaurant
        "directions_car" -> Icons.Rounded.DirectionsCar
        "home" -> Icons.Rounded.Home
        "shopping_bag" -> Icons.Rounded.ShoppingBag
        "medical_services" -> Icons.Rounded.MedicalServices
        "flight" -> Icons.Rounded.Flight
        "school" -> Icons.Rounded.School
        "wifi" -> Icons.Rounded.Wifi
        "payments" -> Icons.Rounded.Payments
        "work" -> Icons.Rounded.Work
        "trending_up" -> Icons.AutoMirrored.Rounded.TrendingUp
        "card_giftcard" -> Icons.Rounded.CardGiftcard
        "add_circle" -> Icons.Rounded.AddCircle
        "more_horiz" -> Icons.Rounded.MoreHoriz
        else -> Icons.Rounded.Category
    }
}
