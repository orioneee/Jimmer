package com.orioneee.jimmer

import com.orioneee.jimmer.private.OkHttp3Interceptor
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.Clock
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import com.orioneee.jimmer.private.room.HttpRequestRepo
import com.orioneee.jimmer.private.room.JimmerDatabase

fun OkHttpClient.Builder.installJimmer(): OkHttpClient.Builder {
    addInterceptor(OkHttp3Interceptor())
    return this
}