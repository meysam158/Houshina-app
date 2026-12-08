package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CurriculumRepository
import com.example.data.UserStorage
import com.example.model.ExerciseType
import com.example.util.toPersianDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("هوشینا", appName)
    }

    @Test
    fun `curriculum has 8 units with 5 lessons and 10+ exercises each`() {
        val units = CurriculumRepository.allUnits
        assertEquals(8, units.size)
        val seenTypes = mutableSetOf<ExerciseType>()
        units.forEach { unit ->
            assertEquals(5, unit.lessons.size)
            unit.lessons.forEach { lesson ->
                assertTrue("Lesson ${lesson.id} should have >=10 exercises", lesson.exercises.size >= 10)
                lesson.exercises.forEach { seenTypes.add(it.type) }
            }
        }
        assertEquals(ExerciseType.entries.toSet(), seenTypes)
    }

    @Test
    fun `user storage saves and loads under hooshina_user_v1`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val storage = UserStorage(context)
        val initial = storage.load().copy(
            onboardingCompleted = true,
            totalXp = 125,
            gems = 80,
        )
        storage.save(initial)
        val reloaded = storage.load()
        assertEquals(true, reloaded.onboardingCompleted)
        assertEquals(125, reloaded.totalXp)
        assertEquals(80, reloaded.gems)

        val json = storage.exportJson(reloaded)
        val imported = storage.importJson(json)
        assertNotNull(imported)
        assertEquals(125, imported?.totalXp)
    }

    @Test
    fun `persian digits converter transforms all digits`() {
        assertEquals("۰۱۲۳۴۵۶۷۸۹", toPersianDigits("0123456789"))
        assertEquals("فصل ۱: ۱۰ درس", toPersianDigits("فصل 1: 10 درس"))
    }
}
