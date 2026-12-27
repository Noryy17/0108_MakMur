package com.makmur.app

import com.makmur.app.data.serverAddress
import org.junit.Assert.assertEquals
import org.junit.Test

class ServerAddressTest {
    @Test
    fun emulatorAndPhoneUseTheirOwnAddress() {
        assertEquals("http://10.0.2.2:3007", serverAddress("ranchu"))
        assertEquals("http://10.0.2.2:3007", serverAddress("goldfish"))
        assertEquals("http://127.0.0.1:3007", serverAddress("qcom"))
    }
}
