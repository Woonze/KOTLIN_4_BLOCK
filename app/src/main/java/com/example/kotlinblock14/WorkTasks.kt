package com.example.kotlinblock14

import android.content.Context
import androidx.work.ArrayCreatingInputMerger
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

data class TaskEightUiState(
    val status: String = "Нажмите кнопку, чтобы начать обработку фото.",
    val progress: Float = 0f,
    val isRunning: Boolean = false,
    val resultText: String = ""
)

object TaskEightState {
    private val _uiState = MutableStateFlow(TaskEightUiState())
    val uiState = _uiState.asStateFlow()

    fun start() {
        _uiState.value = TaskEightUiState(
            status = "Подготавливаем цепочку задач...",
            progress = 0f,
            isRunning = true,
            resultText = ""
        )
    }

    fun update(status: String, progress: Float) {
        _uiState.value = _uiState.value.copy(
            status = status,
            progress = progress,
            isRunning = true
        )
    }

    fun success(path: String) {
        _uiState.value = TaskEightUiState(
            status = "Готово! Фото загружено",
            progress = 1f,
            isRunning = false,
            resultText = "Файл: $path"
        )
    }

    fun error(message: String) {
        _uiState.value = TaskEightUiState(
            status = "Ошибка",
            progress = 0f,
            isRunning = false,
            resultText = message
        )
    }
}

data class CityLoadState(
    val city: String,
    val isLoading: Boolean = false,
    val temperatureText: String = "",
    val isDone: Boolean = false,
    val isError: Boolean = false
)

data class TaskNineUiState(
    val status: String = "Нажмите кнопку, чтобы собрать прогноз.",
    val progress: Float = 0f,
    val isRunning: Boolean = false,
    val resultText: String = "",
    val completedCities: List<String> = emptyList(),
    val cityStates: List<CityLoadState> = listOf(
        CityLoadState("Москва"),
        CityLoadState("Лондон"),
        CityLoadState("Нью-Йорк"),
        CityLoadState("Токио")
    )
)

object TaskNineState {
    private val _uiState = MutableStateFlow(TaskNineUiState())
    val uiState = _uiState.asStateFlow()
    private val cityResults = linkedMapOf<String, Int>()
    private val expectedCities = listOf("Москва", "Лондон", "Нью-Йорк", "Токио")

    fun start() {
        cityResults.clear()
        _uiState.value = TaskNineUiState(
            status = "Загружаем погоду для 4 городов...",
            progress = 0f,
            isRunning = true,
            resultText = "",
            completedCities = emptyList(),
            cityStates = expectedCities.map { CityLoadState(city = it, isLoading = true) }
        )
    }

    @Synchronized
    fun cityCompleted(city: String, temp: Int) {
        cityResults[city] = temp
        val completed = cityResults.keys.toList()
        val remaining = expectedCities.filterNot { cityResults.containsKey(it) }
        val progress = cityResults.size / expectedCities.size.toFloat()
        val status = if (remaining.isEmpty()) {
            "Все данные получены, формируем отчёт..."
        } else {
            "Загружено: ${completed.joinToString()}"
        }
        _uiState.value = _uiState.value.copy(
            status = status,
            progress = progress,
            isRunning = true,
            completedCities = completed,
            cityStates = _uiState.value.cityStates.map { state ->
                if (state.city == city) {
                    state.copy(
                        isLoading = false,
                        isDone = true,
                        temperatureText = "$temp°C"
                    )
                } else {
                    state
                }
            }
        )
    }

    @Synchronized
    fun reportReady(averageText: String) {
        _uiState.value = _uiState.value.copy(
            status = "Отчёт готов!",
            progress = 1f,
            isRunning = false,
            resultText = "Средняя температура $averageText"
        )
    }

    fun error(message: String) {
        _uiState.value = _uiState.value.copy(
            status = "Ошибка",
            progress = 0f,
            isRunning = false,
            resultText = message,
            cityStates = _uiState.value.cityStates.map { state ->
                if (state.isDone) state else state.copy(isLoading = false, isError = true)
            }
        )
    }
}

class CompressPhotoWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.Default) {
        try {
            TaskEightState.update("Сжимаем фото...", 0f)
            repeat(10) { step ->
                delay(120)
                TaskEightState.update("Сжимаем фото...", (step + 1) / 30f)
            }
            val source = inputData.getString(KEY_FILE_PATH) ?: return@withContext Result.failure(
                workDataOf(KEY_ERROR to "Не найден исходный файл")
            )
            Result.success(workDataOf(KEY_FILE_PATH to "compressed_$source"))
        } catch (e: Throwable) {
            TaskEightState.error(e.message ?: "Ошибка при сжатии")
            Result.failure(workDataOf(KEY_ERROR to (e.message ?: "Ошибка при сжатии")))
        }
    }
}

class WatermarkPhotoWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.Default) {
        try {
            TaskEightState.update("Добавляем водяной знак...", 0.34f)
            repeat(10) { step ->
                delay(120)
                TaskEightState.update("Добавляем водяной знак...", 0.34f + ((step + 1) / 30f))
            }
            val source = inputData.getString(KEY_FILE_PATH) ?: return@withContext Result.failure(
                workDataOf(KEY_ERROR to "Не найден файл после сжатия")
            )
            Result.success(workDataOf(KEY_FILE_PATH to "watermarked_$source"))
        } catch (e: Throwable) {
            TaskEightState.error(e.message ?: "Ошибка при добавлении подписи")
            Result.failure(workDataOf(KEY_ERROR to (e.message ?: "Ошибка при добавлении подписи")))
        }
    }
}

class UploadPhotoWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.Default) {
        try {
            TaskEightState.update("Загружаем...", 0.67f)
            repeat(10) { step ->
                delay(120)
                TaskEightState.update("Загружаем...", 0.67f + ((step + 1) / 30f))
            }
            val source = inputData.getString(KEY_FILE_PATH) ?: return@withContext Result.failure(
                workDataOf(KEY_ERROR to "Не найден файл перед загрузкой")
            )
            val uploadedPath = "cloud://uploads/$source"
            TaskEightState.success(uploadedPath)
            Result.success(workDataOf(KEY_FILE_PATH to uploadedPath))
        } catch (e: Throwable) {
            TaskEightState.error(e.message ?: "Ошибка при загрузке")
            Result.failure(workDataOf(KEY_ERROR to (e.message ?: "Ошибка при загрузке")))
        }
    }
}

class CityWeatherWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.Default) {
        try {
            val city = inputData.getString(KEY_CITY) ?: return@withContext Result.failure()
            val temp = inputData.getInt(KEY_TEMP, 0)
            delay(1800)
            TaskNineState.cityCompleted(city, temp)
            Result.success(
                workDataOf(
                    "${city}_name" to city,
                    "${city}_temp" to temp
                )
            )
        } catch (e: Throwable) {
            TaskNineState.error(e.message ?: "Ошибка загрузки погоды")
            Result.failure()
        }
    }
}

class FinalWeatherReportWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.Default) {
        try {
            val temps = inputData.keyValueMap
                .filterKeys { it.endsWith("_temp") }
                .values
                .flatMap { value ->
                    when (value) {
                        is Int -> listOf(value)
                        is IntArray -> value.toList()
                        is Array<*> -> value.filterIsInstance<Int>()
                        else -> emptyList()
                    }
                }
            if (temps.isEmpty()) {
                TaskNineState.error("Не удалось собрать данные городов")
                return@withContext Result.failure()
            }
            delay(1200)
            val average = temps.average()
            val averageText = if (average >= 0) {
                "+${average.toInt()}°C"
            } else {
                "${average.toInt()}°C"
            }
            TaskNineState.reportReady(averageText)
            Result.success(workDataOf(KEY_REPORT to averageText))
        } catch (e: Throwable) {
            TaskNineState.error(e.message ?: "Ошибка формирования отчёта")
            Result.failure()
        }
    }
}

fun startTaskEightWork(context: Context) {
    TaskEightState.start()
    val workManager = WorkManager.getInstance(context)
    val first = OneTimeWorkRequestBuilder<CompressPhotoWorker>()
        .setInputData(workDataOf(KEY_FILE_PATH to "selected_photo.jpg"))
        .build()
    val second = OneTimeWorkRequestBuilder<WatermarkPhotoWorker>().build()
    val third = OneTimeWorkRequestBuilder<UploadPhotoWorker>().build()

    workManager
        .beginUniqueWork(TASK_EIGHT_WORK, ExistingWorkPolicy.REPLACE, first)
        .then(second)
        .then(third)
        .enqueue()
}

fun startTaskNineWork(context: Context) {
    TaskNineState.start()
    val workManager = WorkManager.getInstance(context)
    val cityRequests = listOf(
        "Москва" to -3,
        "Лондон" to 8,
        "Нью-Йорк" to 10,
        "Токио" to 14
    ).map { (city, temp) ->
        OneTimeWorkRequestBuilder<CityWeatherWorker>()
            .setInputData(
                workDataOf(
                    KEY_CITY to city,
                    KEY_TEMP to temp
                )
            )
            .build()
    }

    val finalRequest = OneTimeWorkRequestBuilder<FinalWeatherReportWorker>()
        .setInputMerger(ArrayCreatingInputMerger::class.java)
        .build()

    workManager
        .beginUniqueWork(TASK_NINE_WORK, ExistingWorkPolicy.REPLACE, cityRequests)
        .then(finalRequest)
        .enqueue()
}

const val TASK_EIGHT_WORK = "task_eight_work"
const val TASK_NINE_WORK = "task_nine_work"
const val KEY_FILE_PATH = "file_path"
const val KEY_ERROR = "error_message"
const val KEY_CITY = "city"
const val KEY_TEMP = "temp"
const val KEY_REPORT = "report"
