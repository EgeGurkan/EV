package com.example.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import java.io.BufferedReader
import java.io.InputStreamReader

interface ChargingStationApi {
    suspend fun fetchRealTimePrices(): List<Station>
    suspend fun fetchCampaigns(): List<Campaign>
}

class MockChargingStationApi : ChargingStationApi {
    override suspend fun fetchRealTimePrices(): List<Station> = withContext(Dispatchers.IO) {
        delay(300) // Small visual cushion
        try {
            val url = URL("https://api.github.com/repos/EgeGurkan/EV/contents/EVChargePriceTags.txt?ref=main")
            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.useCaches = false
            connection.setRequestProperty("Accept", "application/vnd.github.v3+json")
            connection.setRequestProperty("User-Agent", "EVChargeApp")
            val jsonText = connection.inputStream.bufferedReader().use { it.readText() }
            val jsonObject = org.json.JSONObject(jsonText)
            val base64Content = jsonObject.getString("content").replace("\n", "")
            val decodedBytes = android.util.Base64.decode(base64Content, android.util.Base64.DEFAULT)
            var text = String(decodedBytes)
            parseTxtToStations(text)
        } catch (e: Exception) {
            e.printStackTrace()
            getFallbackStations()
        }
    }

    internal fun parseTxtToStations(text: String): List<Station> {
        val lines = text.lines()
        val stations = mutableListOf<Station>()
        var currentBrandName = ""
        var acPrice: String? = null
        var dcPrice: String? = null
        var hpcPrice: String? = null
        var parkingFee: Boolean? = null
        var order = 0

        fun commitStation() {
            if (currentBrandName.isNotBlank()) {
                val cleanBrand = currentBrandName.trim()
                val id = when (cleanBrand.lowercase(java.util.Locale.ENGLISH)) {
                    "tesla" -> "tesla"
                    "tesla other" -> "tesla_other"
                    "zes" -> "zes"
                    "wat" -> "wat"
                    "trugo" -> "trugo"
                    "shell recharge" -> "shell"
                    "oncharge" -> "oncharge"
                    "voltrun" -> "voltrun"
                    "eşarj", "esarj" -> "esarj"
                    "enyakıt", "enyakit" -> "enyakit"
                    "beefull" -> "beefull"
                    "5şarj", "5sarj" -> "bessarj"
                    "astor" -> "astor"
                    "aksa" -> "aksa"
                    "lumicle" -> "lumicle"
                    else -> cleanBrand.lowercase(java.util.Locale.ENGLISH).replace(" ", "_")
                }
                
                val displayName = when (cleanBrand) {
                    "Tesla" -> "Tesla (Kendi Aracı)"
                    "Tesla Other" -> "Tesla (Diğer Araç)"
                    "EŞarj" -> "Eşarj"
                    "Shell ReCharge" -> "Shell Recharge"
                    else -> cleanBrand
                }

                stations.add(
                    Station(
                        id = id,
                        name = displayName,
                        acPrice = acPrice,
                        dcPrice = dcPrice,
                        hpcPrice = hpcPrice,
                        dcPriceOther = null,
                        hpcPriceOther = null,
                        displayOrder = order++,
                        parkingFee = parkingFee
                    )
                )
            }
            acPrice = null
            dcPrice = null
            hpcPrice = null
            parkingFee = null
        }

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) {
                if (currentBrandName.isNotBlank()) {
                    commitStation()
                    currentBrandName = ""
                }
                continue
            }

            // "İşgaliye Bedeli Var" / "İşgaliye Bedeli Yok" (also accepts "İşgaliye: Var")
            val folded = trimmed.lowercase(java.util.Locale.forLanguageTag("tr"))
                .replace('ı', 'i').replace('ş', 's').replace('ğ', 'g')
            if (folded.startsWith("isgaliye")) {
                parkingFee = when {
                    Regex("\\bvar\\b").containsMatchIn(folded) -> true
                    Regex("\\byok\\b").containsMatchIn(folded) -> false
                    else -> null
                }
                continue
            }

            if (trimmed.contains(":")) {
                val parts = trimmed.split(":", limit = 2)
                val type = parts[0].trim().uppercase()
                val priceStr = parts[1].trim()
                when (type) {
                    "AC" -> acPrice = priceStr
                    "DC" -> dcPrice = priceStr
                    "HPC" -> hpcPrice = priceStr
                }
            } else {
                if (currentBrandName.isNotBlank()) {
                    commitStation()
                }
                currentBrandName = trimmed
            }
        }
        
        if (currentBrandName.isNotBlank()) {
            commitStation()
        }

        return stations
    }

    private fun getFallbackStations(): List<Station> {
        return listOf(
            Station("tesla", "Tesla (Kendi Aracı)", acPrice = null, dcPrice = "9,90", hpcPrice = "9,90", displayOrder = 0),
            Station("tesla_other", "Tesla (Diğer Araç)", acPrice = null, dcPrice = "12,30", hpcPrice = "12,30", displayOrder = 1),
            Station("zes", "ZES", acPrice = "9,99", dcPrice = "12,99", hpcPrice = "16,49", displayOrder = 2),
            Station("wat", "WAT", acPrice = "9,99", dcPrice = "14,49", hpcPrice = null, displayOrder = 3),
            Station("trugo", "Trugo", acPrice = "9,95", dcPrice = "13,78", hpcPrice = null, displayOrder = 4),
            Station("shell", "Shell Recharge", acPrice = "9,90", dcPrice = "13,50", hpcPrice = "15,99", displayOrder = 5),
            Station("oncharge", "OnCharge", acPrice = "9,99", dcPrice = "13,50", hpcPrice = null, displayOrder = 6),
            Station("voltrun", "Voltrun", acPrice = "10,90", dcPrice = "13,90", hpcPrice = null, displayOrder = 7),
            Station("esarj", "Eşarj", acPrice = "9,90", dcPrice = "14,90", hpcPrice = null, displayOrder = 8),
            Station("enyakit", "EnYakıt", acPrice = "14,90", dcPrice = "14,90", hpcPrice = "14,90", displayOrder = 9),
            Station("beefull", "BeeFull", acPrice = "9,90", dcPrice = "13,99", hpcPrice = null, displayOrder = 10),
            Station("bessarj", "5Şarj", acPrice = "8,99", dcPrice = "15,90", hpcPrice = "15,90", displayOrder = 11),
            Station("astor", "Astor", acPrice = "9,89", dcPrice = "13,99", hpcPrice = null, displayOrder = 12),
            Station("aksa", "Aksa", acPrice = "9,90", dcPrice = "13,99", hpcPrice = "13,99", displayOrder = 13),
            Station("lumicle", "Lumicle", acPrice = "9,99", dcPrice = "13,49", hpcPrice = null, displayOrder = 14)
        )
    }

    override suspend fun fetchCampaigns(): List<Campaign> = withContext(Dispatchers.IO) {
        delay(300)
        try {
            val url = URL("https://api.github.com/repos/EgeGurkan/EV/contents/EVCampaigns.txt?ref=main")
            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.useCaches = false
            connection.setRequestProperty("Accept", "application/vnd.github.v3+json")
            connection.setRequestProperty("User-Agent", "EVChargeApp")
            val jsonText = connection.inputStream.bufferedReader().use { it.readText() }
            val jsonObject = org.json.JSONObject(jsonText)
            val base64Content = jsonObject.getString("content").replace("\n", "")
            val decodedBytes = android.util.Base64.decode(base64Content, android.util.Base64.DEFAULT)
            var text = String(decodedBytes)
            
            parseJsonToCampaigns(text)
        } catch (e: Exception) {
            e.printStackTrace()
            listOf(Campaign("NetErr: ${e.javaClass.simpleName} - ${e.message}", "", ""))
        }
    }

    private fun parseJsonToCampaigns(jsonString: String): List<Campaign> {
        val campaigns = mutableListOf<Campaign>()
        try {
            var cleanedJson = jsonString.trim()
            val startIndex = cleanedJson.indexOf('[')
            if (startIndex >= 0) {
                cleanedJson = cleanedJson.substring(startIndex)
            }
            
            // Fix missing commas between objects
            cleanedJson = cleanedJson.replace(Regex("\\}\\s*\\{"), "},{")
            // Fix trailing comma before array end
            cleanedJson = cleanedJson.replace(Regex(",\\s*\\]"), "]")
            
            val jsonArray = org.json.JSONArray(cleanedJson)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                
                val pCode = obj.optString("promoCode", "")
                val promoCodeValue = if (pCode.isNotEmpty() && pCode != "null") pCode else null
                
                val dDesc = obj.optString("detailedDescription", "")
                val descValue = if (dDesc.isNotEmpty() && dDesc != "null") dDesc else null
                
                campaigns.add(
                    Campaign(
                        title = obj.optString("title", ""),
                        description = obj.optString("description", ""),
                        companyName = obj.optString("companyName", ""),
                        isNew = obj.optBoolean("isNew", false),
                        promoCode = promoCodeValue,
                        detailedDescription = descValue
                    )
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("CampaignParse", "Error: \${e.message} \nJSON: $jsonString")
            if (campaigns.isEmpty()) {
                return listOf(Campaign("ParseErr: ${e.javaClass.simpleName}", "${e.message}", ""))
            }
        }
        return campaigns
    }

    private fun getFallbackCampaigns(): List<Campaign> {
        return listOf(
            Campaign(
                title = "ZES - Vodafone Red Kampanyası", 
                description = "Vodafone Red müşterilerine halka açık ZES istasyonlarında %15 indirim!", 
                companyName = "ZES", 
                isNew = true,
                promoCode = "VODAFONE_RED_ZES",
                detailedDescription = "Vodafone Red'lilere özel ZES halka açık elektrikli araç şarj istasyonlarında %15 indirim fırsatı! İndirimden faydalanmak için Vodafone Yanımda uygulamasından aldığınız kodu, ZES uygulamasında Profil > Kampanyalar menüsüne eklemeniz yeterlidir."
            ),
            Campaign(
                title = "Trugo - Togg Özel Kampanyası", 
                description = "Togg T10X kullanıcılarına tüm Trugo istasyonlarında %25 indirim!", 
                companyName = "Trugo", 
                isNew = true,
                promoCode = null,
                detailedDescription = "Yerli otomobil Togg T10X sahiplerine özel! Tüm Trugo DC ve HPC yüksek hızlı şarj istasyonlarında yapacağınız şarj işlemlerinde sabit %25 indirimden faydalanabilirsiniz. Trugo uygulamanıza Togg'unuza ait şasi numarası (VIN) kayıtlı ise indirim doğrudan sepetinize yansıtılır."
            ),
            Campaign(
                title = "ZES & Zorlu Enerji Ortaklığı",
                description = "Zorlu Enerji mesken abonelerine ZES'te %10 İndirim.",
                companyName = "ZES",
                isNew = false,
                promoCode = null,
                detailedDescription = "Evinde Zorlu Enerji elektriğini kullanan müşterilerimize özel, tüm Türkiye'deki ZES şarj noktalarında geçerli %10 anında indirim uygulaması başladı. Zorlu Enerji TC kimlik numaranızla hesabınızı eşleştirerek indirimi kullanmaya başlayabilirsiniz."
            )
        )
    }
}
