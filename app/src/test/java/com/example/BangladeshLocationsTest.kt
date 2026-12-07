package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.location.BangladeshLocationRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BangladeshLocationsTest {

    @Test
    fun `loads all 8 divisions, 64 districts, upazilas and 12 city corporations accurately`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dataset = BangladeshLocationRepository.load(context)

        val totalUpazilas = dataset.districts.sumOf { it.upazilas.size }
        val totalMunicipalities = dataset.districts.sumOf { it.municipalities.size }
        val totalUnions = dataset.districts.sumOf { d -> d.upazilas.sumOf { it.unions.size } }

        assertEquals(8, dataset.divisions.size)
        assertEquals(64, dataset.districts.size)
        assertTrue("Expected at least 480 upazilas, found $totalUpazilas", totalUpazilas >= 480)
        assertEquals(12, dataset.cityCorporations.size)
        assertTrue("Expected municipalities, found $totalMunicipalities", totalMunicipalities > 0)
        assertTrue("Expected unions, found $totalUnions", totalUnions > 0)
        assertEquals(9, dataset.wards(9).size)
    }

    @Test
    fun `supports bilingual Bengali and English search matching across administrative tiers`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dataset = BangladeshLocationRepository.load(context)

        val dhakaByBn = dataset.divisions.filter { it.matches("ঢাকা") }
        val dhakaByEn = dataset.divisions.filter { it.matches("Dhaka") }
        assertEquals(1, dhakaByBn.size)
        assertEquals(1, dhakaByEn.size)

        val chattogramDiv = dataset.divisions.first { it.en == "Chattogram" }
        val chattogramDistricts = dataset.districtsForDivision(chattogramDiv.id)
        assertEquals(11, chattogramDistricts.size)

        val dhakaDistrict = dataset.districts.first { it.en == "Dhaka" }
        val dhakaCityCorps = dataset.cityCorporationsForDistrict(dhakaDistrict.id)
        assertTrue(dhakaCityCorps.any { it.en.contains("North") })
        assertTrue(dhakaCityCorps.any { it.en.contains("South") })

        val ruralUnions = dhakaDistrict.upazilas.first().unions
        assertTrue(ruralUnions.isNotEmpty())
        assertTrue(dataset.wards(12).any { it.matches("১২") || it.matches("12") })
    }
}
