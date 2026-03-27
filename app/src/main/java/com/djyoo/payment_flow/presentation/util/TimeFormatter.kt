package com.djyoo.payment_flow.presentation.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimeFormatter {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.KOREA)
    fun format(timestamp: Long): String = dateFormat.format(Date(timestamp))
}
