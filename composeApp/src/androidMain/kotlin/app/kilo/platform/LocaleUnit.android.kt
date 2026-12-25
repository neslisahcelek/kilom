package app.kilo.platform

import java.util.Locale

private val IMPERIAL_COUNTRIES = setOf("US", "LR", "MM")

actual fun isImperialLocale(): Boolean {
    val country = Locale.getDefault().country.uppercase(Locale.ROOT)
    return country in IMPERIAL_COUNTRIES
}
