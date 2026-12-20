package com.vinay.skynow

import android.content.Context
import com.google.gson.JsonParseException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import retrofit2.HttpException

/** Converts any exception into a short message a normal user can understand. */
fun Throwable.toUserMessage(context: Context): String = when (this) {
    is UnknownHostException, is ConnectException ->
        context.getString(R.string.error_no_internet)
    is SocketTimeoutException ->
        context.getString(R.string.error_timeout)
    is HttpException ->
        context.getString(R.string.error_server, code())
    is JsonParseException ->
        context.getString(R.string.error_parse)
    else ->
        context.getString(R.string.error_generic)
}
