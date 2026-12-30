package com.aetherstream.app.cast

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.MulticastSocket
import java.net.SocketTimeoutException
import java.net.URL

data class CastDevice(
    val name: String,
    val location: String,
    val avTransportUrl: String,
)

object PhoneCastManager {
    private const val SSDP_ADDR = "239.255.255.250"
    private const val SSDP_PORT = 1900

    suspend fun discover(timeoutMs: Int = 2600): List<CastDevice> = withContext(Dispatchers.IO) {
        val found = linkedMapOf<String, CastDevice>()
        var socket: MulticastSocket? = null
        try {
            socket = MulticastSocket().apply { soTimeout = 700 }
            val msearch = (
                "M-SEARCH * HTTP/1.1\r\n" +
                    "HOST: $SSDP_ADDR:$SSDP_PORT\r\n" +
                    "MAN: \"ssdp:discover\"\r\n" +
                    "MX: 2\r\n" +
                    "ST: urn:schemas-upnp-org:device:MediaRenderer:1\r\n\r\n"
                ).toByteArray(Charsets.UTF_8)
            val group = InetAddress.getByName(SSDP_ADDR)
            socket.send(DatagramPacket(msearch, msearch.size, group, SSDP_PORT))

            val deadline = System.currentTimeMillis() + timeoutMs
            val buf = ByteArray(2048)
            while (System.currentTimeMillis() < deadline) {
                try {
                    val pkt = DatagramPacket(buf, buf.size)
                    socket.receive(pkt)
                    val resp = String(pkt.data, 0, pkt.length, Charsets.UTF_8)
                    val loc = Regex("(?im)^LOCATION:\\s*(\\S+)").find(resp)?.groupValues?.get(1)?.trim() ?: continue
                    if (loc in found) continue
                    val dev = fetchDeviceDescription(loc) ?: continue
                    found[loc] = dev
                } catch (_: SocketTimeoutException) {
                    // Continue scanning until deadline
                }
            }
        } catch (_: Exception) {
        } finally {
            runCatching { socket?.close() }
        }
        found.values.sortedBy { it.name.lowercase() }
    }

    private fun fetchDeviceDescription(location: String): CastDevice? {
        return runCatching {
            val conn = (URL(location).openConnection() as HttpURLConnection).apply {
                connectTimeout = 1200
                readTimeout = 1200
            }
            val xml = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val name = Regex("<friendlyName>([^<]+)</friendlyName>").find(xml)?.groupValues?.get(1)?.trim()
                ?: return@runCatching null
            val ctrlMatch = Regex(
                "<serviceType>urn:schemas-upnp-org:service:AVTransport:[^<]*</serviceType>[\\s\\S]*?<controlURL>([^<]+)</controlURL>",
            ).find(xml) ?: return@runCatching null
            val base = URL(location)
            val controlUrl = URL(base, ctrlMatch.groupValues[1].trim()).toString()
            CastDevice(name = name, location = location, avTransportUrl = controlUrl)
        }.getOrNull()
    }

    suspend fun playUrl(device: CastDevice, streamUrl: String, title: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val escapedUrl = xmlEscape(streamUrl)
            val escapedTitle = xmlEscape(title)
            val metadata = "&lt;DIDL-Lite xmlns=\"urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/\" " +
                "xmlns:dc=\"http://purl.org/dc/elements/1.1/\"&gt;&lt;item id=\"0\" parentID=\"-1\" restricted=\"1\"&gt;" +
                "&lt;dc:title&gt;$escapedTitle&lt;/dc:title&gt;&lt;res protocolInfo=\"http-get:*:video/*:*\"&gt;$escapedUrl&lt;/res&gt;" +
                "&lt;/item&gt;&lt;/DIDL-Lite&gt;"

            val setUriBody = """
                <?xml version="1.0" encoding="utf-8"?>
                <s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/" s:encodingStyle="http://schemas.xmlsoap.org/soap/encoding/">
                  <s:Body>
                    <u:SetAVTransportURI xmlns:u="urn:schemas-upnp-org:service:AVTransport:1">
                      <InstanceID>0</InstanceID>
                      <CurrentURI>$escapedUrl</CurrentURI>
                      <CurrentURIMetaData>$metadata</CurrentURIMetaData>
                    </u:SetAVTransportURI>
                  </s:Body>
                </s:Envelope>
            """.trimIndent()
            soapPost(device.avTransportUrl, "urn:schemas-upnp-org:service:AVTransport:1#SetAVTransportURI", setUriBody)

            val playBody = """
                <?xml version="1.0" encoding="utf-8"?>
                <s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/" s:encodingStyle="http://schemas.xmlsoap.org/soap/encoding/">
                  <s:Body>
                    <u:Play xmlns:u="urn:schemas-upnp-org:service:AVTransport:1">
                      <InstanceID>0</InstanceID>
                      <Speed>1</Speed>
                    </u:Play>
                  </s:Body>
                </s:Envelope>
            """.trimIndent()
            soapPost(device.avTransportUrl, "urn:schemas-upnp-org:service:AVTransport:1#Play", playBody)
        }
    }

    private fun soapPost(url: String, soapAction: String, xmlBody: String) {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 2000
            readTimeout = 2500
            setRequestProperty("Content-Type", "text/xml; charset=\"utf-8\"")
            setRequestProperty("SOAPACTION", "\"$soapAction\"")
        }
        conn.outputStream.use { it.write(xmlBody.toByteArray(Charsets.UTF_8)) }
        val code = conn.responseCode
        conn.disconnect()
        if (code !in 200..299) error("Cast renderer responded HTTP $code")
    }

    private fun xmlEscape(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")
}