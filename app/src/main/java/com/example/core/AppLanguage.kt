package com.example.core

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.AppLang
import com.example.data.OrderStatus
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.data.UserRole
import com.example.data.VegCategory

val LocalAppLang = staticCompositionLocalOf { AppLang.HI }

fun t(lang: AppLang, en: String, hi: String): String =
    if (lang == AppLang.HI) hi else en

object AppStrings {
    fun appName(lang: AppLang) = t(lang, "SabziSetu", "सब्ज़ी सेतु")
    fun tagline(lang: AppLang) = t(lang, "Fresh from Farmers to Your Home", "किसान से सीधे आपके घर तक")

    fun roleLabel(lang: AppLang, role: UserRole) = when (role) {
        UserRole.CUSTOMER -> t(lang, "Customer", "ग्राहक")
        UserRole.FARMER -> t(lang, "Farmer", "किसान")
        UserRole.ADMIN -> t(lang, "Admin", "एडमिन")
    }

    fun categoryLabel(lang: AppLang, category: VegCategory) = when (category) {
        VegCategory.ALL -> t(lang, "All", "सभी")
        VegCategory.DAILY -> t(lang, "Daily Staples", "रोज़मर्रा")
        VegCategory.GREENS -> t(lang, "Fresh Greens", "हरी सब्ज़ियाँ")
        VegCategory.SEASONAL -> t(lang, "Seasonal", "मौसमी")
        VegCategory.HERBS -> t(lang, "Herbs & Chilli", "धनिया व मिर्च")
    }

    fun statusLabel(lang: AppLang, status: OrderStatus) = when (status) {
        OrderStatus.PLACED -> t(lang, "Order Placed", "ऑर्डर दिया गया")
        OrderStatus.FARMER_ACCEPTED -> t(lang, "Farmer Accepted", "किसान ने स्वीकार किया")
        OrderStatus.ADMIN_CONFIRMED -> t(lang, "Admin Confirmed", "एडमिन ने पुष्टि की")
        OrderStatus.PREPARING -> t(lang, "Preparing Order", "ऑर्डर तैयार हो रहा है")
        OrderStatus.OUT_FOR_DELIVERY -> t(lang, "Out for Delivery", "डिलीवरी के लिए निकला")
        OrderStatus.DELIVERED -> t(lang, "Delivered", "डिलीवर हो गया")
        OrderStatus.SUCCESSFUL -> t(lang, "Order Successful", "ऑर्डर सफल")
        OrderStatus.REJECTED -> t(lang, "Rejected", "अस्वीकृत")
        OrderStatus.CANCELLED -> t(lang, "Cancelled", "रद्द किया गया")
    }

    fun paymentStatusLabel(lang: AppLang, status: PaymentStatus) = when (status) {
        PaymentStatus.PENDING -> t(lang, "Payment Pending", "भुगतान बाकी")
        PaymentStatus.CASH_RECEIVED -> t(lang, "Cash Received", "नकद प्राप्त")
        PaymentStatus.UPI_RECEIVED -> t(lang, "UPI Payment Received", "UPI भुगतान प्राप्त")
        PaymentStatus.COMPLETED -> t(lang, "Payment Completed", "भुगतान पूर्ण")
    }

    fun paymentMethodLabel(lang: AppLang, method: PaymentMethod) = when (method) {
        PaymentMethod.CASH_ON_DELIVERY -> t(lang, "Cash on Delivery", "डिलीवरी पर नकद")
        PaymentMethod.UPI_AT_DELIVERY -> t(lang, "UPI at Delivery", "डिलीवरी पर UPI")
        PaymentMethod.GOOGLE_PAY -> t(lang, "Google Pay (at Doorstep)", "Google Pay (डिलीवरी पर)")
        PaymentMethod.PHONE_PE -> t(lang, "PhonePe (at Doorstep)", "PhonePe (डिलीवरी पर)")
        PaymentMethod.PAYTM -> t(lang, "Paytm (at Doorstep)", "Paytm (डिलीवरी पर)")
        PaymentMethod.OTHER_UPI -> t(lang, "Other UPI App", "अन्य UPI ऐप")
    }

    fun deliveredBannerMessage(lang: AppLang) = t(
        lang,
        "Your order has been successfully delivered to your home.",
        "आपका ऑर्डर आपके घर तक पहुँचा दिया गया है।"
    )

    fun payAfterDeliveryNote(lang: AppLang) = t(
        lang,
        "Pay After Delivery Only — Zero advance payment at checkout.",
        "केवल डिलीवरी के बाद भुगतान — ऑर्डर करते समय कोई अग्रिम भुगतान नहीं।"
    )
}
