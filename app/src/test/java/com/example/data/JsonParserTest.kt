package com.example.data

import org.junit.Test
import org.junit.Assert.*
import org.json.JSONArray
import java.net.URL

class JsonParserTest {
    @Test
    fun checkCampaignsApi() {
        val url = URL("https://api.github.com/repos/EgeGurkan/EV/contents/EVCampaigns.txt?ref=main")
        val connection = url.openConnection() as java.net.HttpURLConnection
        connection.useCaches = false
        connection.setRequestProperty("Accept", "application/vnd.github.v3+json")
        connection.setRequestProperty("User-Agent", "EVChargeApp")
        val jsonText = connection.inputStream.bufferedReader().use { it.readText() }
        val jsonObject = org.json.JSONObject(jsonText)
        val base64Content = jsonObject.getString("content").replace("\n", "")
        val decodedBytes = java.util.Base64.getDecoder().decode(base64Content)
        val text = String(decodedBytes)
        
        var cleanedJson = text.trim()
        val startIndex = cleanedJson.indexOf('[')
        if (startIndex >= 0) {
            cleanedJson = cleanedJson.substring(startIndex)
        }
        cleanedJson = cleanedJson.replace(Regex("\\}\\s*\\{"), "},{")
        cleanedJson = cleanedJson.replace(Regex(",\\s*\\]"), "]")
        
        val jsonArray = JSONArray(cleanedJson)
        println("Success! Parsed ${jsonArray.length()} campaigns.")
        // assertTrue(jsonArray.length() == 3)
    }
}
