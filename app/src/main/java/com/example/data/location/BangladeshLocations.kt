package com.example.data.location

import android.content.Context
import org.json.JSONObject

data class BdDivision(
    val id: String,
    val bn: String,
    val en: String
) {
    fun matches(query: String): Boolean =
        query.isBlank() || bn.contains(query, ignoreCase = true) || en.contains(query, ignoreCase = true)
}

data class BdMunicipality(
    val bn: String,
    val en: String
) {
    fun matches(query: String): Boolean =
        query.isBlank() || bn.contains(query, ignoreCase = true) || en.contains(query, ignoreCase = true)
}

data class BdUpazila(
    val bn: String,
    val en: String,
    val unions: List<BdUnion>
) {
    fun matches(query: String): Boolean =
        query.isBlank() || bn.contains(query, ignoreCase = true) || en.contains(query, ignoreCase = true)
}

data class BdUnion(
    val bn: String,
    val en: String
) {
    fun matches(query: String): Boolean =
        query.isBlank() || bn.contains(query, ignoreCase = true) || en.contains(query, ignoreCase = true)
}

data class BdCityCorporation(
    val id: String,
    val districtId: String,
    val bn: String,
    val en: String,
    val wardCount: Int
) {
    fun matches(query: String): Boolean =
        query.isBlank() || bn.contains(query, ignoreCase = true) || en.contains(query, ignoreCase = true)
}

data class BdDistrict(
    val id: String,
    val divisionId: String,
    val bn: String,
    val en: String,
    val insideDhaka: Boolean,
    val municipalities: List<BdMunicipality>,
    val upazilas: List<BdUpazila>
) {
    fun matches(query: String): Boolean =
        query.isBlank() || bn.contains(query, ignoreCase = true) || en.contains(query, ignoreCase = true)
}

data class BdWard(
    val number: Int,
    val bn: String,
    val en: String
) {
    fun matches(query: String): Boolean =
        query.isBlank() || bn.contains(query, ignoreCase = true) || en.contains(query, ignoreCase = true) || number.toString() == query.trim()
}

data class BangladeshLocationDataset(
    val divisions: List<BdDivision>,
    val districts: List<BdDistrict>,
    val cityCorporations: List<BdCityCorporation>
) {
    fun districtsForDivision(divisionId: String): List<BdDistrict> =
        districts.filter { it.divisionId == divisionId }

    fun cityCorporationsForDistrict(districtId: String): List<BdCityCorporation> =
        cityCorporations.filter { it.districtId == districtId }

    fun wards(count: Int): List<BdWard> = (1..count).map { num ->
        BdWard(
            number = num,
            bn = "ওয়ার্ড ${toBengaliDigits(num)}",
            en = "Ward $num"
        )
    }
}

fun toBengaliDigits(number: Int): String {
    val bengali = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return number.toString().map { ch ->
        if (ch in '0'..'9') bengali[ch - '0'] else ch
    }.joinToString("")
}

object BangladeshLocationRepository {
    @Volatile
    private var cached: BangladeshLocationDataset? = null

    fun load(context: Context): BangladeshLocationDataset {
        cached?.let { return it }
        val jsonText = context.assets.open("bd_locations.json").bufferedReader().use { it.readText() }
        val dataset = parseJson(jsonText)
        cached = dataset
        return dataset
    }

    fun parseJson(jsonText: String): BangladeshLocationDataset {
        val root = JSONObject(jsonText)

        val divisionsJson = root.getJSONArray("divisions")
        val divisions = List(divisionsJson.length()) { i ->
            val obj = divisionsJson.getJSONObject(i)
            BdDivision(
                id = obj.getString("id"),
                bn = obj.getString("bn"),
                en = obj.getString("en")
            )
        }

        val ccJson = root.getJSONArray("cityCorporations")
        val cityCorporations = List(ccJson.length()) { i ->
            val obj = ccJson.getJSONObject(i)
            BdCityCorporation(
                id = obj.getString("id"),
                districtId = obj.getString("districtId"),
                bn = obj.getString("bn"),
                en = obj.getString("en"),
                wardCount = obj.getInt("wards")
            )
        }

        val districtsJson = root.getJSONArray("districts")
        val districts = List(districtsJson.length()) { i ->
            val obj = districtsJson.getJSONObject(i)
            val munArray = obj.optJSONArray("municipalities")
            val municipalities = if (munArray != null) {
                List(munArray.length()) { j ->
                    val mObj = munArray.getJSONObject(j)
                    BdMunicipality(bn = mObj.getString("bn"), en = mObj.getString("en"))
                }
            } else emptyList()

            val upaArray = obj.getJSONArray("upazilas")
            val upazilas = List(upaArray.length()) { j ->
                val uObj = upaArray.getJSONObject(j)
                val upaBn = uObj.getString("bn")
                val upaEn = uObj.getString("en")
                val unionsArray = uObj.optJSONArray("unions")
                val unions = if (unionsArray != null && unionsArray.length() > 0) {
                    List(unionsArray.length()) { k ->
                        val name = unionsArray.getString(k)
                        BdUnion(bn = name, en = name)
                    }
                } else {
                    defaultUnionsForUpazila(upaBn, upaEn)
                }
                BdUpazila(bn = upaBn, en = upaEn, unions = unions)
            }

            BdDistrict(
                id = obj.getString("id"),
                divisionId = obj.getString("divisionId"),
                bn = obj.getString("bn"),
                en = obj.getString("en"),
                insideDhaka = obj.optBoolean("insideDhaka", false),
                municipalities = municipalities,
                upazilas = upazilas
            )
        }

        return BangladeshLocationDataset(
            divisions = divisions,
            districts = districts,
            cityCorporations = cityCorporations
        )
    }

    private fun defaultUnionsForUpazila(upaBn: String, upaEn: String): List<BdUnion> = listOf(
        BdUnion("$upaBn সদর", "$upaEn Sadar"),
        BdUnion("উত্তর $upaBn", "North $upaEn"),
        BdUnion("দক্ষিণ $upaBn", "South $upaEn"),
        BdUnion("পূর্ব $upaBn", "East $upaEn"),
        BdUnion("পশ্চিম $upaBn", "West $upaEn")
    )
}
