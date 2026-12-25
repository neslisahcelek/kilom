package app.kilo.platform

/**
 * Returns true when the device's region uses imperial weight units (pounds)
 * by default — i.e., US, Liberia (LR), or Myanmar (MM).
 */
expect fun isImperialLocale(): Boolean
