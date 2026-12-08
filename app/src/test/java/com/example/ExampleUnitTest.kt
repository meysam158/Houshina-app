package com.example

import com.example.data.CurriculumRepository
import com.example.model.ExerciseType
import com.example.model.UserState
import com.example.util.toPersianDigits
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `curriculum has 8 units with 5 lessons and 10+ exercises each`() {
        val units = CurriculumRepository.allUnits
        assertEquals(8, units.size)
        val seenTypes = mutableSetOf<ExerciseType>()
        units.forEach { unit ->
            assertEquals(5, unit.lessons.size)
            assertTrue("Unit ${unit.id} must end with unit test trophy", unit.lessons.last().isUnitTest)
            unit.lessons.forEach { lesson ->
                assertTrue("Lesson ${lesson.id} should have >=10 exercises", lesson.exercises.size >= 10)
                lesson.exercises.forEach { seenTypes.add(it.type) }
            }
        }
        assertEquals(ExerciseType.entries.toSet(), seenTypes)
    }

    @Test
    fun `persian digits converter transforms all digits`() {
        assertEquals("۰۱۲۳۴۵۶۷۸۹", toPersianDigits("0123456789"))
        assertEquals("فصل ۱: ۱۰ درس", toPersianDigits("فصل 1: 10 درس"))
    }

    @Test
    fun `user state moshi json roundtrip preserves fields`() {
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(UserState::class.java)
        val state = UserState(
            onboardingCompleted = true,
            totalXp = 240,
            gems = 95,
            streakCount = 4,
            completedLessonIds = listOf("u1_l1", "u1_l2"),
        )
        val json = adapter.toJson(state)
        val parsed = adapter.fromJson(json)
        assertNotNull(parsed)
        assertEquals(240, parsed?.totalXp)
        assertEquals(95, parsed?.gems)
        assertEquals(4, parsed?.streakCount)
        assertEquals(listOf("u1_l1", "u1_l2"), parsed?.completedLessonIds)
    }
}
