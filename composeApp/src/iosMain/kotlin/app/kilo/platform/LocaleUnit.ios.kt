package app.kilo.platform

import platform.Foundation.NSLocale
import platform.Foundation.countryCode
import platform.Foundation.currentLocale

private val IMPERIAL_COUNTRIES = setOf("US", "LR", "MM")

actual fun isImperialLocale(): Boolean {
    val country = NSLocale.currentLocale.countryCode?.uppercase() ?: return false
    return country in IMPERIAL_COUNTRIES
}
