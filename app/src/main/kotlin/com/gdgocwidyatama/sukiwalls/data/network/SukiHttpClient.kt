package com.gdgocwidyatama.sukiwalls.data.network

import java.net.InetAddress
import java.util.concurrent.TimeUnit
import okhttp3.Dns
import okhttp3.OkHttpClient

/** Session 5's DNS workaround, scoped to the committee's API and image host. */
class CommitteeDns(private val systemDns: Dns = Dns.SYSTEM) : Dns {
    override fun lookup(hostname: String): List<InetAddress> =
        if (hostname.equals("lumiwalls.pavelc4.workers.dev", ignoreCase = true)) {
            listOf("104.21.69.51", "172.67.204.229").map(InetAddress::getByName)
        } else {
            systemDns.lookup(hostname)
        }
}

object SukiHttpClient {
    val client: OkHttpClient = OkHttpClient.Builder()
        .dns(CommitteeDns())
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(45, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()
}
