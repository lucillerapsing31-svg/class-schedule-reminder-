package com.example.classschedulereminder.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.classschedulereminder.data.AppDatabase
import com.example.classschedulereminder.data.ClassEntity
import com.example.classschedulereminder.data.Repository
import com.example.classschedulereminder.data.TaskEntity
import com.example.classschedulereminder.data.UserAccount

/**
 * Shared sample data for the Compose previews.
 * Effects such as LaunchedEffect are not run by the preview renderer, so the
 * screens start from their empty state; these values are used where a screen
 * accepts data directly (user rows, class rows, etc.).
 */
@Composable
internal fun previewRepository(): Repository {
    val context = LocalContext.current
    return Repository(AppDatabase.get(context), context.applicationContext ?: context)
}

internal val PreviewUser = UserAccount(
    id = 1,
    name = "Juan Dela Cruz",
    email = "juan@example.com",
    program = "BS Information Technology",
    school = "Sample University"
)

internal val PreviewClass = ClassEntity(
    id = 1,
    userId = 1,
    subject = "Mobile App Development",
    instructor = "Prof. Santos",
    room = "Room 301",
    color = 0,
    startMin = 9 * 60,
    endMin = 10 * 60 + 30,
    remindMin = 15,
    createdAt = 0L,
    days = listOf(2, 4)
)

internal val PreviewTasks = listOf(
    TaskEntity(
        id = 1,
        title = "Submit final project",
        subject = "Mobile App Development",
        dueAt = System.currentTimeMillis() + 86_400_000L,
        kind = "Project",
        done = false
    ),
    TaskEntity(
        id = 2,
        title = "Quiz on Kotlin basics",
        subject = "Programming 2",
        dueAt = System.currentTimeMillis() + 172_800_000L,
        kind = "Quiz",
        done = false
    ),
    TaskEntity(
        id = 3,
        title = "Midterm exam",
        subject = "Data Structures",
        dueAt = System.currentTimeMillis() + 259_200_000L,
        kind = "Exam",
        done = false
    )
)
