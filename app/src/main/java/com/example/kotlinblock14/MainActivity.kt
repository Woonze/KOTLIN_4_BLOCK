package com.example.kotlinblock14

import android.Manifest
import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import android.net.Uri
import kotlin.random.Random
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.system.measureTimeMillis
import com.example.kotlinblock14.ui.theme.KotlinBlock14Theme
import androidx.activity.compose.rememberLauncherForActivityResult

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KotlinBlock14Theme {
                ModuleFourApp()
            }
        }
    }
}

private val appJson = Json { ignoreUnknownKeys = true }

@Composable
fun ModuleFourApp() {
    val sections = listOf(
        "Задание 1",
        "Задание 2",
        "Задание 3",
        "Задание 4",
        "Задание 5",
        "Задание 6",
        "Задание 7",
        "Задание 8",
        "Задание 9",
        "Задание 10",
        "Задание 11",
        "Задание 12",
        "Задание 13",
        "Задание 14"
    )
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ScrollableTabRow(selectedTabIndex = selectedTab) {
                sections.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> TaskOneScreen()
                1 -> TaskTwoScreen()
                2 -> TaskThreeScreen()
                3 -> TaskFourScreen()
                4 -> TaskFiveScreen()
                5 -> TaskSixScreen()
                6 -> TaskSevenScreen()
                7 -> TaskEightScreen()
                8 -> TaskNineScreen()
                9 -> TaskTenScreen()
                10 -> TaskElevenScreen()
                11 -> TaskTwelveScreen()
                12 -> TaskThirteenScreen()
                else -> TaskFourteenScreen()
            }
        }
    }
}

@Composable
private fun TaskOneScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var resultText by remember { mutableStateOf("Нажмите кнопку, чтобы запустить три параллельные операции.") }
    var isRunning by remember { mutableStateOf(false) }

    ScreenColumn {
        TaskHeader(
            title = "Параллельная загрузка и обработка данных",
            subtitle = "Три async-задачи запускаются параллельно, затем выводится общий результат и время выполнения."
        )

        Button(
            onClick = {
                scope.launch {
                    try {
                        isRunning = true
                        resultText = runTaskOne(context)
                    } finally {
                        isRunning = false
                    }
                }
            },
            enabled = !isRunning
        ) {
            Text(if (isRunning) "Выполняется..." else "Запустить задание 1")
        }

        if (isRunning) {
            Spacer(modifier = Modifier.height(12.dp))
            CircularProgressIndicator()
        }

        Spacer(modifier = Modifier.height(16.dp))
        ConsoleBlock(text = resultText)
    }
}

@Composable
private fun TaskTwoScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var timeoutInput by remember { mutableStateOf("2") }
    var resultText by remember { mutableStateOf("Поиск будет выполнен по json-файлам, скопированным во внутреннюю директорию приложения.") }
    var directoryPath by remember { mutableStateOf("") }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        directoryPath = ensureDuplicateDirectory(context).absolutePath
    }

    ScreenColumn {
        TaskHeader(
            title = "Поиск дубликатов по SHA-256",
            subtitle = "Поиск идет параллельно по всем json-файлам. Общий лимит времени задан через withTimeoutOrNull."
        )

        Text("Директория: $directoryPath")
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = timeoutInput,
            onValueChange = { timeoutInput = it.filter(Char::isDigit) },
            label = { Text("Таймаут в секундах") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                scope.launch {
                    try {
                        isRunning = true
                        val timeoutSeconds = timeoutInput.toLongOrNull() ?: 2L
                        resultText = runTaskTwo(context, timeoutSeconds)
                        directoryPath = ensureDuplicateDirectory(context).absolutePath
                    } finally {
                        isRunning = false
                    }
                }
            },
            enabled = !isRunning
        ) {
            Text(if (isRunning) "Поиск..." else "Запустить задание 2")
        }

        if (isRunning) {
            Spacer(modifier = Modifier.height(12.dp))
            CircularProgressIndicator()
        }

        Spacer(modifier = Modifier.height(16.dp))
        ConsoleBlock(text = resultText)
    }
}

@Composable
private fun TaskThreeScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var allRepos by remember { mutableStateOf<List<GithubRepo>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<GithubRepo>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    var isLoadingRepos by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        allRepos = readAssetJson(context, "github_repos.json")
        results = allRepos
        isLoadingRepos = false
    }

    val debouncedSearch = remember(scope, allRepos) {
        scope.debounce<String>(500L) { text ->
            searchJob?.cancel()
            searchJob = scope.launch {
                try {
                    isSearching = true
                    results = withContext(Dispatchers.Default) {
                        delay(700)
                        if (text.isBlank()) {
                            allRepos
                        } else {
                            allRepos.filter { repo ->
                                repo.fullName.contains(text, ignoreCase = true) ||
                                    repo.description.contains(text, ignoreCase = true) ||
                                    repo.language.contains(text, ignoreCase = true)
                            }
                        }
                    }
                } finally {
                    isSearching = false
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TaskHeader(
            title = "Поиск репозиториев GitHub с debounce",
            subtitle = "Поиск не выполняется на каждый символ. Предыдущая задача отменяется, если пользователь продолжает ввод."
        )

        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                debouncedSearch(it)
            },
            label = { Text("Введите запрос") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoadingRepos) {
            CircularProgressIndicator()
        } else {
            Text("Найдено: ${results.size}")
        }

        if (isSearching) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Идет поиск...")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(results, key = { it.id }) { repo ->
                Surface(
                    tonalElevation = 2.dp,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(repo.fullName, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(repo.description)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Language: ${repo.language}")
                        Text("Stars: ${repo.stargazersCount}")
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskFourScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var posts by remember { mutableStateOf<List<PostUiState>>(emptyList()) }
    var feedJob by remember { mutableStateOf<Job?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    fun refreshFeed() {
        feedJob?.cancel()
        feedJob = scope.launch {
            try {
                isRefreshing = true
                posts = loadPostsSkeleton(context)
                val comments = readAssetJson<List<PostComment>>(context, "comments.json")
                supervisorScope {
                    posts.forEach { post ->
                        launch {
                            val updatedPost = loadPostDetails(post, comments)
                            posts = posts.map { current ->
                                if (current.id == updatedPost.id) updatedPost else current
                            }
                        }
                    }
                }
            } finally {
                isRefreshing = false
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshFeed()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TaskHeader(
            title = "Социальная лента",
            subtitle = "Каждый пост догружает аватарку и комментарии параллельно. Обновление отменяет текущие задачи."
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Постов: ${posts.size}")
            Button(
                onClick = { refreshFeed() }
            ) {
                Text(if (isRefreshing) "Перезапустить" else "Обновить")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(posts, key = { it.id }) { post ->
                PostCard(post = post)
            }
        }
    }
}

@Composable
private fun TaskFiveScreen() {
    val context = LocalContext.current
    val counterSeconds by CounterServiceState.seconds.collectAsState()
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    ScreenColumn {
        TaskHeader(
            title = "Foreground service: счётчик времени",
            subtitle = "Сервис запускается по кнопке, каждую секунду увеличивает счётчик и обновляет уведомление."
        )

        Text(
            text = "$counterSeconds",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    if (!requestNotificationsIfNeeded(context, notificationLauncher)) {
                        return@Button
                    }
                    val intent = Intent(context, CounterForegroundService::class.java)
                    ContextCompat.startForegroundService(context, intent)
                }
            ) {
                Text("Старт")
            }

            Button(
                onClick = {
                    val intent = Intent(context, CounterForegroundService::class.java)
                    context.stopService(intent)
                }
            ) {
                Text("Стоп")
            }
        }
    }
}

@Composable
private fun TaskSixScreen() {
    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }
    var secondsInput by remember { mutableStateOf("30") }
    var infoText by remember {
        mutableStateOf("Введите число секунд и запустите одноразовый таймер. После завершения сервис покажет уведомление и остановит себя.")
    }

    ScreenColumn {
        TaskHeader(
            title = "Background service: одноразовый таймер",
            subtitle = "Сервис ждёт указанное время, показывает уведомление и сам завершает работу."
        )

        OutlinedTextField(
            value = secondsInput,
            onValueChange = { secondsInput = it.filter(Char::isDigit) },
            label = { Text("Секунды") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val seconds = secondsInput.toIntOrNull() ?: 0
                if (seconds > 0) {
                    if (!requestNotificationsIfNeeded(context, notificationLauncher)) {
                        infoText = "Сначала разрешите уведомления, затем запустите таймер ещё раз."
                        return@Button
                    }
                    val intent = Intent(context, OneShotTimerService::class.java).apply {
                        putExtra(OneShotTimerService.EXTRA_SECONDS, seconds)
                    }
                    context.startService(intent)
                    infoText = "Таймер запущен на $seconds сек."
                } else {
                    infoText = "Введите число больше 0."
                }
            }
        ) {
            Text("Запустить таймер")
        }

        Spacer(modifier = Modifier.height(16.dp))
        ConsoleBlock(text = infoText)
    }
}

@Composable
private fun TaskSevenScreen() {
    val logTag = "TaskSevenScreen"
    val context = LocalContext.current
    var isBound by remember { mutableStateOf(false) }
    var isServiceRegistered by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Сервис не подключён") }
    var latestNumber by remember { mutableStateOf(0) }
    var boundService by remember { mutableStateOf<RandomNumberBoundService?>(null) }
    var pollJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()

    val connection = remember {
        object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                scope.launch {
                    Log.d(logTag, "onServiceConnected")
                    val binder = service as? RandomNumberBoundService.LocalBinder
                    boundService = binder?.getService()
                    isBound = boundService != null
                    statusText = if (isBound) {
                        "Сервис подключён"
                    } else {
                        "Не удалось получить Binder сервиса"
                    }
                }
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                scope.launch {
                    Log.d(logTag, "onServiceDisconnected")
                    isBound = false
                    isServiceRegistered = false
                    statusText = "Сервис отключён системой"
                    boundService = null
                    pollJob?.cancel()
                    pollJob = null
                }
            }
        }
    }

    LaunchedEffect(isBound, boundService) {
        pollJob?.cancel()
        if (isBound && boundService != null) {
            pollJob = scope.launch {
                while (true) {
                    latestNumber = boundService?.currentNumber() ?: 0
                    delay(1000)
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (isServiceRegistered) {
                runCatching { context.unbindService(connection) }
                context.stopService(Intent(context, RandomNumberBoundService::class.java))
                isServiceRegistered = false
            }
            pollJob?.cancel()
            pollJob = null
        }
    }

    ScreenColumn {
        TaskHeader(
            title = "Bind service: случайное число каждую секунду",
            subtitle = "Приложение привязывается к сервису, сервис генерирует случайное число от 0 до 100, UI показывает последнее значение."
        )

        Text(
            text = "$latestNumber",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(statusText)
        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    if (!isBound) {
                        val intent = Intent(context, RandomNumberBoundService::class.java).apply {
                            setPackage(context.packageName)
                        }
                        statusText = "Подключение..."
                        boundService = null
                        latestNumber = 0
                        context.startService(intent)
                        isServiceRegistered = context.bindService(
                            intent,
                            connection,
                            Context.BIND_AUTO_CREATE
                        )
                        Log.d(logTag, "bindService result = $isServiceRegistered")
                        if (!isServiceRegistered) {
                            statusText = "bindService вернул false"
                        }
                    }
                },
                enabled = !isBound
            ) {
                Text("Подключиться")
            }

            Button(
                onClick = {
                    if (isServiceRegistered) {
                        runCatching { context.unbindService(connection) }
                        context.stopService(Intent(context, RandomNumberBoundService::class.java))
                        isServiceRegistered = false
                        isBound = false
                        statusText = "Сервис отключён"
                        boundService = null
                        pollJob?.cancel()
                        pollJob = null
                    }
                },
                enabled = isBound
            ) {
                Text("Отключиться")
            }
        }
    }
}

@Composable
private fun TaskEightScreen() {
    val context = LocalContext.current
    val taskState by TaskEightState.uiState.collectAsState()

    ScreenColumn {
        TaskHeader(
            title = "WorkManager: последовательная цепочка",
            subtitle = "Фото проходит три последовательных шага: сжатие, подпись и имитация загрузки в облако."
        )

        Text(taskState.status, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        if (taskState.isRunning) {
            LinearProgressIndicator(
                progress = { taskState.progress },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { startTaskEightWork(context) },
            enabled = !taskState.isRunning
        ) {
            Text("Начать обработку и загрузку")
        }

        Spacer(modifier = Modifier.height(16.dp))
        ConsoleBlock(
            text = if (taskState.resultText.isBlank()) {
                "Результат появится после завершения цепочки."
            } else {
                taskState.resultText
            }
        )
    }
}

@Composable
private fun TaskNineScreen() {
    val context = LocalContext.current
    val taskState by TaskNineState.uiState.collectAsState()

    ScreenColumn {
        TaskHeader(
            title = "WorkManager: параллельная обработка погоды",
            subtitle = "Погода для четырёх городов собирается параллельно. У каждого города своё состояние загрузки прямо на экране."
        )

        Text(taskState.status, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        if (taskState.isRunning) {
            LinearProgressIndicator(
                progress = { taskState.progress },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text("Готово городов: ${taskState.completedCities.size}")
        }

        Spacer(modifier = Modifier.height(16.dp))

        taskState.cityStates.forEach { cityState ->
            Surface(
                tonalElevation = 2.dp,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(cityState.city, fontWeight = FontWeight.Medium)
                    when {
                        cityState.isLoading -> {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        }

                        cityState.isDone -> {
                            Text(cityState.temperatureText, fontWeight = FontWeight.Bold)
                        }

                        cityState.isError -> {
                            Text("Ошибка", color = MaterialTheme.colorScheme.error)
                        }

                        else -> {
                            Text("Ожидание")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { startTaskNineWork(context) },
            enabled = !taskState.isRunning
        ) {
            Text("Собрать прогноз")
        }

        Spacer(modifier = Modifier.height(16.dp))
        ConsoleBlock(
            text = if (taskState.resultText.isBlank()) {
                "Финальный отчёт появится после завершения всех Worker-ов."
            } else {
                taskState.resultText
            }
        )
    }
}

@Composable
private fun TaskTenScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { }
    var isLoading by remember { mutableStateOf(false) }
    var addressText by remember { mutableStateOf("Нажмите кнопку, чтобы получить текущий адрес.") }
    var coordsText by remember { mutableStateOf("") }

    ScreenColumn {
        TaskHeader(
            title = "Определение местоположения и обратное геокодирование",
            subtitle = "Получаем текущие координаты через FusedLocationProviderClient и преобразуем их в читаемый адрес."
        )

        Button(
            onClick = {
                scope.launch {
                    if (!hasLocationPermissions(context)) {
                        locationLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            )
                        )
                        addressText = "Сначала предоставьте разрешения на геолокацию и нажмите кнопку ещё раз."
                        return@launch
                    }

                    try {
                        isLoading = true
                        val location = getCurrentDeviceLocation(context)
                        if (location == null) {
                            addressText = "Не удалось получить текущие координаты. Проверьте GPS и интернет."
                            coordsText = ""
                        } else {
                            coordsText = "lat: %.5f, lng: %.5f".format(
                                location.latitude,
                                location.longitude
                            )
                            addressText = reverseGeocode(
                                context,
                                location.latitude,
                                location.longitude
                            )
                        }
                    } catch (e: Exception) {
                        addressText = e.message ?: "Ошибка получения адреса."
                        coordsText = ""
                    } finally {
                        isLoading = false
                    }
                }
            },
            enabled = !isLoading
        ) {
            Text(if (isLoading) "Получаем..." else "Получить мой адрес")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
        }

        Text(addressText, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Text(coordsText)
    }
}

@Composable
private fun TaskElevenScreen() {
    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }
    var isEnabled by remember { mutableStateOf(TabletReminderManager.isEnabled(context)) }
    var nextReminderText by remember { mutableStateOf(TabletReminderManager.nextReminderLabel(context)) }
    var messageText by remember {
        mutableStateOf(
            if (isEnabled) nextReminderText else "Напоминание выключено."
        )
    }

    fun refreshState() {
        isEnabled = TabletReminderManager.isEnabled(context)
        nextReminderText = TabletReminderManager.nextReminderLabel(context)
        messageText = if (isEnabled) nextReminderText else "Напоминание выключено."
    }

    LaunchedEffect(Unit) {
        refreshState()
    }

    ScreenColumn {
        TaskHeader(
            title = "Напоминание о таблетке",
            subtitle = "Точный будильник ставится на ближайшие 20:00, а после перезагрузки телефона напоминание восстанавливается автоматически."
        )

        Text(
            text = "Напоминание о таблетке",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(nextReminderText)
        Spacer(modifier = Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(
                        if (isEnabled) {
                            androidx.compose.ui.graphics.Color(0xFF2E7D32)
                        } else {
                            androidx.compose.ui.graphics.Color.Gray
                        }
                    )
            )
            Text(if (isEnabled) "Включено" else "Выключено")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (isEnabled) {
                    TabletReminderManager.disableReminder(context)
                    refreshState()
                } else {
                    if (!requestNotificationsIfNeeded(context, notificationLauncher)) {
                        messageText = "Сначала разрешите уведомления, затем нажмите кнопку ещё раз."
                        return@Button
                    }
                    val enabled = TabletReminderManager.enableReminder(context)
                    if (enabled) {
                        refreshState()
                    } else {
                        messageText = "Разрешите точные будильники в настройках системы."
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                            context.startActivity(intent)
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isEnabled) "Выключить напоминание" else "Включить напоминание")
        }

        Spacer(modifier = Modifier.height(16.dp))
        ConsoleBlock(text = messageText)
    }
}

@Composable
private fun TaskTwelveScreen(
    viewModel: AnimalFactsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    ScreenColumn {
        TaskHeader(
            title = "Cold Flow: случайные факты о животных",
            subtitle = "Каждое нажатие запускает новый cold Flow: идёт задержка, затем приходит случайный факт."
        )

        Button(
            onClick = { viewModel.loadFact() },
            enabled = !state.isLoading
        ) {
            Text(if (state.isLoading) "Загрузка..." else "Новый факт!")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (state.isLoading) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
        }

        AnimatedVisibility(
            visible = state.hasFact || !state.isLoading,
            enter = fadeIn()
        ) {
            Surface(
                tonalElevation = 3.dp,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Факт дня", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(state.fact)
                }
            }
        }
    }
}

@Composable
private fun TaskThirteenScreen(
    viewModel: CurrencyRateViewModel = viewModel()
) {
    val state by viewModel.rate.collectAsState()
    val isUp = state.rate > state.previousRate
    val isDown = state.rate < state.previousRate
    val arrow = when {
        isUp -> "▲"
        isDown -> "▼"
        else -> "•"
    }
    val arrowColor = when {
        isUp -> Color(0xFF2E7D32)
        isDown -> Color(0xFFC62828)
        else -> MaterialTheme.colorScheme.onSurface
    }

    ScreenColumn {
        TaskHeader(
            title = "StateFlow: живой курс валют",
            subtitle = "Курс обновляется каждые 5 секунд автоматически, а кнопка позволяет получить новое значение сразу."
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "${state.rate} RUB",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = arrow,
                fontSize = 32.sp,
                color = arrowColor,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text("Предыдущее значение: ${state.previousRate} RUB")
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.refreshNow() }
        ) {
            Text("Обновить сейчас")
        }
    }
}

@Composable
private fun TaskFourteenScreen(
    viewModel: CompassViewModel = viewModel()
) {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val accelerometer = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }
    val magnetometer = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    }
    val uiState by viewModel.uiState.collectAsState()
    val animatedRotation by animateFloatAsState(
        targetValue = -uiState.azimuth,
        animationSpec = tween(durationMillis = 400),
        label = "compass_rotation"
    )

    DisposableEffect(accelerometer, magnetometer) {
        if (accelerometer == null || magnetometer == null) {
            viewModel.setSensorUnavailable()
            onDispose { }
        } else {
            val gravityValues = FloatArray(3)
            val magneticValues = FloatArray(3)
            var hasGravity = false
            var hasMagnetic = false

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    when (event?.sensor?.type) {
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravityValues, 0, 3)
                            hasGravity = true
                        }

                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, magneticValues, 0, 3)
                            hasMagnetic = true
                        }
                    }

                    if (hasGravity && hasMagnetic) {
                        val rotationMatrix = FloatArray(9)
                        val orientationAngles = FloatArray(3)
                        val success = SensorManager.getRotationMatrix(
                            rotationMatrix,
                            null,
                            gravityValues,
                            magneticValues
                        )
                        if (success) {
                            SensorManager.getOrientation(rotationMatrix, orientationAngles)
                            val azimuth = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                            val normalized = (azimuth + 360f) % 360f
                            viewModel.updateAzimuth(normalized)
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            sensorManager.registerListener(
                listener,
                accelerometer,
                SensorManager.SENSOR_DELAY_UI
            )
            sensorManager.registerListener(
                listener,
                magnetometer,
                SensorManager.SENSOR_DELAY_UI
            )

            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF10161D))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Компас",
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(28.dp))

        if (!uiState.hasSensor) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Устройство не поддерживает датчик ориентации",
                    color = Color.Red,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Text(
                text = "N",
                color = Color(0xFFE53935),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .aspectRatio(1f)
                ) {
                    drawCircle(
                        color = Color(0xFF1A232D),
                        style = Stroke(width = 8.dp.toPx())
                    )

                    rotate(animatedRotation) {
                        val centerX = size.width / 2
                        val centerY = size.height / 2
                        val top = size.height * 0.12f
                        val bottom = size.height * 0.88f

                        val northPath = Path().apply {
                            moveTo(centerX, top)
                            lineTo(centerX - 22.dp.toPx(), centerY)
                            lineTo(centerX + 22.dp.toPx(), centerY)
                            close()
                        }
                        drawPath(
                            path = northPath,
                            color = Color(0xFFE53935)
                        )

                        val southPath = Path().apply {
                            moveTo(centerX, bottom)
                            lineTo(centerX - 22.dp.toPx(), centerY)
                            lineTo(centerX + 22.dp.toPx(), centerY)
                            close()
                        }
                        drawPath(
                            path = southPath,
                            color = Color(0xFF8E8E93)
                        )

                        drawCircle(
                            color = Color.White,
                            radius = 6.dp.toPx(),
                            center = center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Азимут: ${uiState.azimuth.toInt()}°",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PostCard(post: PostUiState) {
    Surface(
        tonalElevation = 2.dp,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarBlock(post = post)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(post.title, fontWeight = FontWeight.Bold)
                    Text("Состояние: ${post.stateLabel}")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(post.body)
            Spacer(modifier = Modifier.height(12.dp))

            Text("Комментарии", fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))

            when {
                post.commentsLoading -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Загрузка комментариев...")
                    }
                }

                post.commentsError != null -> {
                    Text("Ошибка: ${post.commentsError}", color = MaterialTheme.colorScheme.error)
                    PlaceholderComments()
                }

                else -> {
                    post.comments.forEach { comment ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(comment.name, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(comment.body)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AvatarBlock(post: PostUiState) {
    when {
        post.avatarLoading -> {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            }
        }

        post.avatarError != null || post.avatarUrl == null -> {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.errorContainer),
                contentAlignment = Alignment.Center
            ) {
                Text("!", color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.Bold)
            }
        }

        else -> {
            AsyncImage(
                model = post.avatarUrl,
                contentDescription = "Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
private fun ScreenColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
private fun TaskHeader(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(6.dp))
    Text(subtitle)
    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
private fun ConsoleBlock(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(text)
    }
}

suspend fun runTaskOne(context: Context): String {
    val users = readAssetJson<List<UserDto>>(context, "users.json")
    val sales = readAssetJson<SalesDto>(context, "sales.json")
    val weather = readAssetJson<List<WeatherDto>>(context, "weather.json")

    val results = mutableListOf<String>()
    var hasError = false

    val elapsed = measureTimeMillis {
        coroutineScope {
            val usersTask = async {
                try {
                    delay(1800)
                    randomFailure("Не удалось загрузить пользователей")
                    users.map { it.name }
                } catch (e: Exception) {
                    hasError = true
                    listOf("Ошибка: ${e.message}")
                }
            }

            val salesTask = async {
                try {
                    delay(1200)
                    randomFailure("Не удалось загрузить продажи")
                    sales.items.associate { it.product to it.qty }
                } catch (e: Exception) {
                    hasError = true
                    mapOf("Ошибка" to -1)
                }
            }

            val weatherTask = async {
                try {
                    delay(2500)
                    randomFailure("Не удалось загрузить погоду")
                    weather.map { "${it.city}: ${it.temp}°C" }
                } catch (e: Exception) {
                    hasError = true
                    listOf("Ошибка: ${e.message}")
                }
            }

            results += "Пользователи: ${usersTask.await()}"
            results += "Продажи: ${salesTask.await()}"
            results += "Погода: ${weatherTask.await()}"
        }
    }

    val status = if (hasError) {
        "Одна из задач завершилась с ошибкой, но программа не упала."
    } else {
        "Все задачи завершились успешно."
    }

    return buildString {
        appendLine(status)
        appendLine()
        results.forEach { appendLine(it) }
        appendLine()
        append("Общее время: ${elapsed / 1000.0} сек")
    }
}

suspend fun runTaskTwo(context: Context, timeoutSeconds: Long): String {
    val searchDir = ensureDuplicateDirectory(context)
    var message = ""

    val elapsed = measureTimeMillis {
        message = withTimeoutOrNull(timeoutSeconds * 1000) {
            val files = withContext(Dispatchers.IO) {
                searchDir.walkTopDown()
                    .filter { it.isFile && it.extension.equals("json", ignoreCase = true) }
                    .toList()
            }

            val fileHashes = coroutineScope {
                files.map { file ->
                    async {
                        file to calculateSha256(file)
                    }
                }.map { it.await() }
            }

            val duplicates = fileHashes
                .groupBy({ it.second }, { it.first.absolutePath })
                .filterValues { it.size > 1 }

            buildString {
                appendLine("Просканировано файлов: ${files.size}")
                appendLine("Таймаут: $timeoutSeconds сек")
                appendLine()
                if (duplicates.isEmpty()) {
                    append("Дубликаты не найдены.")
                } else {
                    appendLine("Найдены группы дубликатов:")
                    duplicates.values.forEachIndexed { index, group ->
                        appendLine("Группа ${index + 1}:")
                        group.forEach { appendLine(it) }
                        appendLine()
                    }
                }
            }
        } ?: "Поиск прерван по таймауту"
    }

    return "$message\nВремя выполнения: ${elapsed / 1000.0} сек"
}

suspend fun calculateSha256(file: File): String {
    delay(800)
    return withContext(Dispatchers.IO) {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = file.readBytes()
        val hash = digest.digest(bytes)
        hash.joinToString("") { "%02x".format(it) }
    }
}

@Composable
private fun PlaceholderComments() {
    Text("Комментарии недоступны.")
}

suspend fun loadPostsSkeleton(context: Context): List<PostUiState> {
    val posts = withContext(Dispatchers.IO) {
        readAssetJson<List<SocialPostDto>>(context, "social_posts.json")
    }
    return posts.map { post ->
        PostUiState(
            id = post.id,
            title = post.title,
            body = post.body,
            avatarSeedUrl = post.avatarUrl
        )
    }
}

suspend fun loadPostDetails(post: PostUiState, comments: List<PostComment>): PostUiState = supervisorScope {
    val avatarTask: Deferred<Result<String>> = async {
        try {
            delay(700)
            randomFailure("Аватарка не загрузилась", 8)
            Result.success(post.avatarSeedUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    val commentsTask: Deferred<Result<List<PostComment>>> = async {
        try {
            delay(900)
            randomFailure("Комментарии не загрузились", 8)
            Result.success(comments.filter { it.postId == post.id })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    val avatarResult = avatarTask.await()
    val commentsResult = commentsTask.await()

    post.copy(
        avatarLoading = false,
        commentsLoading = false,
        avatarUrl = avatarResult.getOrNull(),
        avatarError = avatarResult.exceptionOrNull()?.message,
        comments = commentsResult.getOrNull().orEmpty(),
        commentsError = commentsResult.exceptionOrNull()?.message
    )
}

private suspend inline fun <reified T> readAssetJson(context: Context, assetName: String): T {
    val jsonString = withContext(Dispatchers.IO) {
        context.assets.open(assetName).bufferedReader().use { it.readText() }
    }
    return appJson.decodeFromString(jsonString)
}

suspend fun ensureDuplicateDirectory(context: Context): File = withContext(Dispatchers.IO) {
    val rootDir = File(context.filesDir, "duplicate_search")
    if (rootDir.exists()) {
        return@withContext rootDir
    }

    rootDir.mkdirs()
    copyAssetFolder(context, "duplicates", rootDir)
    rootDir
}

suspend fun copyAssetFolder(context: Context, assetPath: String, targetDir: File) {
    withContext(Dispatchers.IO) {
        val assetManager = context.assets
        val items = assetManager.list(assetPath).orEmpty()
        items.forEach { name ->
            val childAssetPath = "$assetPath/$name"
            val childTarget = File(targetDir, name)
            val children = assetManager.list(childAssetPath).orEmpty()
            if (children.isEmpty()) {
                assetManager.open(childAssetPath).use { input ->
                    childTarget.outputStream().use { output -> input.copyTo(output) }
                }
            } else {
                childTarget.mkdirs()
                copyAssetFolder(context, childAssetPath, childTarget)
            }
        }
    }
}

fun randomFailure(message: String, chancePercent: Int = 30) {
    if (Random.nextInt(100) < chancePercent) {
        throw IllegalStateException(message)
    }
}

private fun requestNotificationsIfNeeded(
    context: Context,
    launcher: androidx.activity.result.ActivityResultLauncher<String>
): Boolean {
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return false
        }
    }
    return true
}

private fun hasLocationPermissions(context: Context): Boolean {
    val coarseGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val fineGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    return coarseGranted && fineGranted
}

@SuppressLint("MissingPermission")
private suspend fun getCurrentDeviceLocation(context: Context): android.location.Location? {
    val client = LocationServices.getFusedLocationProviderClient(context)
    return suspendCancellableCoroutine { continuation ->
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                continuation.resume(location)
            }
            .addOnFailureListener { error ->
                continuation.resumeWithException(error)
            }
    }
}

private suspend fun reverseGeocode(
    context: Context,
    latitude: Double,
    longitude: Double
): String = withContext(Dispatchers.IO) {
    val geocoder = Geocoder(context, Locale.getDefault())
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        suspendCancellableCoroutine { continuation ->
            geocoder.getFromLocation(
                latitude,
                longitude,
                1,
                object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        val addressText = addresses.firstOrNull()?.toReadableAddress()
                            ?: "Адрес не найден. Проверьте интернет или доступность Geocoder."
                        continuation.resume(addressText)
                    }

                    override fun onError(errorMessage: String?) {
                        continuation.resume(
                            errorMessage ?: "Не удалось выполнить обратное геокодирование."
                        )
                    }
                }
            )
        }
    } else {
        @Suppress("DEPRECATION")
        val addresses = geocoder.getFromLocation(latitude, longitude, 1)
        addresses?.firstOrNull()?.toReadableAddress()
            ?: "Адрес не найден. Проверьте интернет или доступность Geocoder."
    }
}

private fun Address.toReadableAddress(): String {
    val parts = listOfNotNull(
        thoroughfare,
        subThoroughfare,
        locality,
        adminArea,
        countryName
    )
    return if (parts.isEmpty()) {
        getAddressLine(0) ?: "Адрес не найден."
    } else {
        parts.joinToString(", ")
    }
}

fun <T> CoroutineScope.debounce(
    waitMs: Long = 500L,
    destinationFunction: (T) -> Unit
): (T) -> Unit {
    var debounceJob: Job? = null
    return { param: T ->
        debounceJob?.cancel()
        debounceJob = launch {
            delay(waitMs)
            destinationFunction(param)
        }
    }
}

@Serializable
data class UserDto(
    val id: Int,
    val name: String
)

@Serializable
data class SalesDto(
    val today: String,
    val items: List<SalesItemDto>
)

@Serializable
data class SalesItemDto(
    val product: String,
    val qty: Int,
    val revenue: Int
)

@Serializable
data class WeatherDto(
    val city: String,
    val temp: Int,
    val condition: String
)

@Serializable
data class GithubRepo(
    val id: Int,
    @SerialName("full_name")
    val fullName: String,
    val description: String,
    @SerialName("stargazers_count")
    val stargazersCount: Int,
    val language: String
)

@Serializable
data class SocialPostDto(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
    val avatarUrl: String
)

@Serializable
data class PostComment(
    val postId: Int,
    val id: Int,
    val name: String,
    val body: String
)

data class PostUiState(
    val id: Int,
    val title: String,
    val body: String,
    val avatarSeedUrl: String,
    val avatarUrl: String? = null,
    val avatarLoading: Boolean = true,
    val avatarError: String? = null,
    val comments: List<PostComment> = emptyList(),
    val commentsLoading: Boolean = true,
    val commentsError: String? = null
) {
    val stateLabel: String
        get() = when {
            avatarLoading || commentsLoading -> "Loading"
            avatarError != null || commentsError != null -> "Error"
            else -> "Ready"
        }
}
