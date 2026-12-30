package dev.bartuzen.qbitcontroller.utils

import androidx.compose.runtime.Composable
import kotlinx.datetime.toNSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterShortStyle
import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleCountryCode
import platform.Foundation.NSNumberFormatter
import platform.Foundation.currentLocale
import kotlin.time.Instant

actual fun Instant.formatDate() = NSDateFormatter().apply {
    dateStyle = NSDateFormatterShortStyle
    timeStyle = NSDateFormatterShortStyle
}.stringFromDate(toNSDate())

@Composable
actual fun getCountryName(countryCode: String) =
    NSLocale.currentLocale.displayNameForKey(NSLocaleCountryCode, countryCode) ?: countryCode

actual fun getDecimalSeparator() = NSNumberFormatter().apply {
    locale = NSLocale.currentLocale
}.decimalSeparator.first()
