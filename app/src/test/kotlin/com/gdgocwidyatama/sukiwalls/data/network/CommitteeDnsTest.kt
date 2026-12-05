package com.gdgocwidyatama.sukiwalls.data.network

import java.net.InetAddress
import okhttp3.Dns
import org.junit.Assert.*
import org.junit.Test

class CommitteeDnsTest {
    @Test fun `committee workaround is restricted to the required host`() {
        val lookedUp = mutableListOf<String>()
        val dns = CommitteeDns(object : Dns {
            override fun lookup(hostname: String): List<InetAddress> {
                lookedUp += hostname
                return listOf(InetAddress.getByAddress(byteArrayOf(127, 0, 0, 1)))
            }
        })
        assertEquals(listOf("104.21.69.51", "172.67.204.229"), dns.lookup("lumiwalls.pavelc4.workers.dev").map { it.hostAddress })
        assertTrue(lookedUp.isEmpty())
        listOf("images.unsplash.com", "other.workers.dev").forEach { hostname ->
            assertEquals("127.0.0.1", dns.lookup(hostname).single().hostAddress)
        }
        assertEquals(listOf("images.unsplash.com", "other.workers.dev"), lookedUp)
    }
}
