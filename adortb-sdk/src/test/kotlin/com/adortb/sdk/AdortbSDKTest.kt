package com.adortb.sdk

import com.google.gson.Gson
import org.junit.Assert.*
import org.junit.Test

class AdResponseTest {

    private val gson = Gson()

    @Test
    fun `parse BidResponse with banner bid`() {
        val json = """
        {
            "id": "resp-001",
            "seatbid": [{
                "bid": [{
                    "id": "bid-001",
                    "impid": "slot_xxx",
                    "price": 1.5,
                    "adm": "<div>Banner Ad</div>",
                    "nurl": "http://example.com/nurl",
                    "w": 320,
                    "h": 50
                }]
            }],
            "cur": "USD"
        }
        """
        val response = gson.fromJson(json, BidResponse::class.java)
        assertEquals("resp-001", response.id)
        val bid = response.seatbid?.firstOrNull()?.bid?.firstOrNull()
        assertNotNull(bid)
        assertEquals(1.5, bid!!.price, 0.001)
        assertEquals("<div>Banner Ad</div>", bid.adm)
        assertEquals(320, bid.w)
        assertEquals(50, bid.h)
        assertEquals("USD", response.cur)
    }

    @Test
    fun `parse BidResponse with native bid`() {
        val json = """
        {
            "id": "resp-002",
            "seatbid": [{
                "bid": [{
                    "id": "bid-002",
                    "impid": "slot_native",
                    "price": 2.0,
                    "native": {
                        "title": "Test Ad",
                        "description": "Test description",
                        "image_url": "http://example.com/img.jpg",
                        "click_url": "http://example.com/click",
                        "sponsored_by": "TestBrand"
                    }
                }]
            }]
        }
        """
        val response = gson.fromJson(json, BidResponse::class.java)
        val native = response.seatbid?.firstOrNull()?.bid?.firstOrNull()?.native
        assertNotNull(native)
        assertEquals("Test Ad", native!!.title)
        assertEquals("TestBrand", native.sponsoredBy)
        assertEquals("http://example.com/img.jpg", native.imageUrl)
    }

    @Test
    fun `parse empty seatbid`() {
        val json = """{"id": "resp-003", "seatbid": [], "cur": "USD"}"""
        val response = gson.fromJson(json, BidResponse::class.java)
        assertTrue(response.seatbid?.isEmpty() ?: true)
    }

    @Test
    fun `AdError messages are not null`() {
        assertNotNull(AdError.NotInitialized.message)
        assertNotNull(AdError.NoBid.message)
        assertNotNull(AdError.InvalidResponse.message)
        assertNotNull(AdError.NetworkError(Exception("err")).message)
    }
}

class AdSizeTest {

    @Test
    fun `banner 320x50 dimensions`() {
        assertEquals(320, AdSize.BANNER_320_50.width)
        assertEquals(50, AdSize.BANNER_320_50.height)
    }

    @Test
    fun `banner 300x250 dimensions`() {
        assertEquals(300, AdSize.BANNER_300_250.width)
        assertEquals(250, AdSize.BANNER_300_250.height)
    }

    @Test
    fun `banner 728x90 dimensions`() {
        assertEquals(728, AdSize.BANNER_728_90.width)
        assertEquals(90, AdSize.BANNER_728_90.height)
    }
}

class EventPayloadTest {

    private val gson = Gson()

    @Test
    fun `EventPayload serializes correctly`() {
        val payload = EventPayload(
            type = "impression",
            slot_id = "slot_abc",
            timestamp = 1700000000000L,
            app_bundle = "com.example.app",
            device_id = "device-123"
        )
        val json = gson.toJson(payload)
        val parsed = gson.fromJson(json, Map::class.java)
        assertEquals("impression", parsed["type"])
        assertEquals("slot_abc", parsed["slot_id"])
        assertEquals("device-123", parsed["device_id"])
    }

    @Test
    fun `EventType values are correct`() {
        assertEquals("impression", EventType.IMPRESSION.value)
        assertEquals("click", EventType.CLICK.value)
        assertEquals("viewable", EventType.VIEWABLE.value)
    }
}

class AdortbConfigTest {

    @Test
    fun `config stores values correctly`() {
        val config = AdortbConfig(
            publisherId = "pub_123",
            serverUrl = "http://localhost:8080",
            eventUrl = "http://localhost:8083",
            timeout = 5000L
        )
        assertEquals("pub_123", config.publisherId)
        assertEquals("http://localhost:8080", config.serverUrl)
        assertEquals("http://localhost:8083", config.eventUrl)
        assertEquals(5000L, config.timeout)
    }

    @Test
    fun `default event url derived from server url`() {
        val config = AdortbConfig(
            publisherId = "pub_123",
            serverUrl = "http://localhost:8080"
        )
        assertTrue(config.eventUrl.contains("8083"))
    }
}
