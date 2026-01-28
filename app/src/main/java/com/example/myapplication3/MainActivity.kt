package com.example.myapplication3

import android.Manifest
import androidx.compose.material.icons.filled.BatteryFull
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import android.content.Intent
import com.example.myapplication3.R
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.widget.CalendarView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.myapplication3.ui.theme.MyApplication3Theme
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.example.myapplication3.WeatherRepository
import com.example.myapplication3.WeatherDay
import coil.compose.rememberAsyncImagePainter
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.res.stringResource
import kotlin.jvm.java


@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        LocaleHelper.setLocale(this, LocaleHelper.getLanguage(this))
        super.onCreate(savedInstanceState)
        setContent {
            MyApplication3Theme {
                MainScreen()
            }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase, LocaleHelper.getLanguage(newBase)))
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        LocaleHelper.setLocale(this, LocaleHelper.getLanguage(this))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: AppViewModel = viewModel()) {
    val context = LocalContext.current
    val tasks by viewModel.tasks.collectAsState(initial = emptyList())

    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var taskToEdit by remember { mutableStateOf<Task?>(null) }
    var showTaskSheet by remember { mutableStateOf(false) }
    var showDetailsSheet by remember { mutableStateOf(false) }
    var selectedTaskForDetails by remember { mutableStateOf<Task?>(null) }

    var showSuccessAnimation by remember { mutableStateOf(false) }
    var showDeleteAnimation by remember { mutableStateOf(false) }

    var selectedWeatherDate by remember { mutableStateOf<Long?>(null) }
    var weatherInfo by remember { mutableStateOf<WeatherDay?>(null) }
    var isLoadingWeather by remember { mutableStateOf(false) }

    val weatherSheetState = rememberModalBottomSheetState()
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    val successComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.approve))
    val deleteComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.delete))
    val successProgress by animateLottieCompositionAsState(successComposition, isPlaying = showSuccessAnimation, restartOnPlay = true)
    val deleteProgress by animateLottieCompositionAsState(deleteComposition, isPlaying = showDeleteAnimation, restartOnPlay = true)

    val splashComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.hummingbird))
    val splashProgress by animateLottieCompositionAsState(splashComposition, isPlaying = remember { mutableStateOf(true) }.value)
    var showSplashAnimation by remember { mutableStateOf(true) }

    var batteryLevel by remember { mutableStateOf<Int?>(null) }
    var timerSeconds by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        scope.launch(Dispatchers.IO) { viewModel.init(context) }
    }

    LaunchedEffect(selectedDate) {
        selectedDate?.let { date ->
            isLoadingWeather = true
            weatherInfo = WeatherRepository.getWeatherForDate(context, date)  // ← теперь с Room!
            isLoadingWeather = false
            if (weatherInfo != null) {
                selectedWeatherDate = date
            }
        }
    }

    DisposableEffect(Unit) {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        context.registerReceiver(BatteryStatusReceiver, filter)
        onDispose { context.unregisterReceiver(BatteryStatusReceiver) }
    }
    LaunchedEffect(BatteryStatusReceiver.batteryPercentage) {
        batteryLevel = BatteryStatusReceiver.batteryPercentage
    }


    val timerReceiver = remember { TimerUpdateReceiver { secs -> timerSeconds = secs } }
    DisposableEffect(Unit) {
        val filter = IntentFilter(TimerService.ACTION_UPDATE)
        LocalBroadcastManager.getInstance(context).registerReceiver(timerReceiver, filter)
        onDispose { LocalBroadcastManager.getInstance(context).unregisterReceiver(timerReceiver) }
    }
    LaunchedEffect(Unit) {
        if (!TimerService.isRunning) {
            context.startService(Intent(context, TimerService::class.java))
        }
    }


    LaunchedEffect(Unit) {
        while (splashProgress < 1f) delay(50)
        delay(300)
        showSplashAnimation = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color(0xFF121212),
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.app_name), color = Color.White) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E1E1E)),
                    actions = {
                        IconButton(onClick = { context.startActivity(Intent(context, SettingsActivity::class.java)) }) {
                            Icon(painterResource(android.R.drawable.ic_menu_preferences), "Настройки", tint = Color.White)
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { taskToEdit = null; showTaskSheet = true }, containerColor = Color(0xFF6200EE)) {
                    Text("+", color = Color.White, fontSize = 24.sp)
                }
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFF121212))) {


                Row(
                    modifier = Modifier.fillMaxWidth().background(Color(0xFF1E1E1E)).padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BatteryFull, null, tint = Color(0xFF00E676))
                        Spacer(Modifier.width(8.dp))
                        Text("${batteryLevel ?: "--"}%", color = Color.White, fontSize = 16.sp)
                    }
                    Text(formatTime(timerSeconds), color = Color.Cyan, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }

                CalendarView(tasks = tasks, onDateSelected = { selectedDate = it })
                Spacer(Modifier.height(16.dp))

                val tasksOnDate = selectedDate?.let { date ->
                    tasks.filter { task ->
                        Calendar.getInstance().apply { timeInMillis = task.dueDate }.let { taskCal ->
                            Calendar.getInstance().apply { timeInMillis = date }.let { selCal ->
                                taskCal.get(Calendar.YEAR) == selCal.get(Calendar.YEAR) &&
                                        taskCal.get(Calendar.MONTH) == selCal.get(Calendar.MONTH) &&
                                        taskCal.get(Calendar.DAY_OF_MONTH) == selCal.get(Calendar.DAY_OF_MONTH)
                            }
                        }
                    }
                } ?: emptyList()

                if (selectedDate == null) {
                    Box(Modifier.weight(1f), Alignment.Center) {
                        Text(stringResource(R.string.select_date), color = Color.White.copy(0.7f))
                    }
                } else if (tasksOnDate.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth().padding(16.dp), Alignment.Center) {
                        Text(stringResource(R.string.no_tasks), color = Color.White.copy(0.5f))
                    }
                } else {
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tasksOnDate.sortedBy { it.dueDate }) { task ->
                            TaskItem(task = task) {
                                selectedTaskForDetails = task
                                showDetailsSheet = true
                            }
                        }
                    }
                }
            }
        }


        if (showDetailsSheet && selectedTaskForDetails != null) {
            ModalBottomSheet(onDismissRequest = { showDetailsSheet = false }, sheetState = sheetState, containerColor = Color(0xFF2D2D2D)) {
                TaskDetailSheet(
                    task = selectedTaskForDetails!!,
                    onEdit = {
                        taskToEdit = selectedTaskForDetails
                        showTaskSheet = true
                        showDetailsSheet = false
                    },
                    onDelete = {
                        viewModel.deleteTask(selectedTaskForDetails!!)
                        EventCalendarWidget.updateWidget(context)
                        showDetailsSheet = false
                        showDeleteAnimation = true
                        scope.launch {
                            while (deleteProgress < 1f) delay(50)
                            delay(300)
                            showDeleteAnimation = false
                        }
                    },
                    onClose = { showDetailsSheet = false }
                )
            }
        }


        if (showTaskSheet) {
            ModalBottomSheet(onDismissRequest = { showTaskSheet = false }, sheetState = sheetState, containerColor = Color(0xFF2D2D2D)) {
                TaskEditSheet(
                    task = taskToEdit,
                    onSave = { updatedTask ->
                        if (taskToEdit == null) viewModel.addTask(updatedTask) else viewModel.updateTask(updatedTask)
                        EventCalendarWidget.updateWidget(context)
                        showTaskSheet = false
                        showSuccessAnimation = true
                        scope.launch { delay(2500); showSuccessAnimation = false }
                    },
                    onDismiss = { showTaskSheet = false; taskToEdit = null }
                )
            }
        }


        if (showSuccessAnimation && successComposition != null) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(0.4f)), Alignment.Center) {
                LottieAnimation(successComposition, { successProgress }, Modifier.size(250.dp))
            }
        }
        if (showDeleteAnimation && deleteComposition != null) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(0.5f)), Alignment.Center) {
                LottieAnimation(deleteComposition, { deleteProgress }, Modifier.size(250.dp))
            }
        }
        if (showSplashAnimation && splashComposition != null) {
            Box(Modifier.fillMaxSize().background(Color.White), Alignment.Center) {
                LottieAnimation(splashComposition, { splashProgress }, Modifier.size(250.dp))
            }
        }


        if (selectedWeatherDate != null) {
            ModalBottomSheet(
                onDismissRequest = { selectedWeatherDate = null },
                sheetState = weatherSheetState,
                containerColor = Color(0xFF1E1E1E)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(stringResource(R.string.weather_almaty), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).format(Date(selectedWeatherDate!!)),
                        fontSize = 18.sp, color = Color.Cyan
                    )
                    Spacer(Modifier.height(24.dp))

                    if (isLoadingWeather) {
                        CircularProgressIndicator(color = Color(0xFF6200EE))
                        Spacer(Modifier.height(16.dp))
                        Text(stringResource(R.string.loading), color = Color.White.copy(0.7f))
                    } else if (weatherInfo != null) {
                        Image(
                            painter = rememberAsyncImagePainter(weatherInfo!!.iconUrl, placeholder = painterResource(android.R.drawable.ic_menu_gallery)),
                            contentDescription = "Погода",
                            modifier = Modifier.size(140.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text("${weatherInfo!!.temp_max}° / ${weatherInfo!!.temp_min}°", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(Modifier.height(8.dp))
                        Text(weatherInfo!!.description, fontSize = 20.sp, color = Color.White.copy(0.9f), textAlign = TextAlign.Center)
                    } else {
                        Text("Нет данных о погоде", color = Color.Red)
                    }
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}
fun formatTime(seconds: Int): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) {
        "%02d:%02d:%02d".format(h, m, s)
    } else {
        "%02d:%02d".format(m, s)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditSheet(
    task: Task?,
    onSave: (Task) -> Unit,
    onDismiss: () -> Unit
) {
    var taskName by remember(task?.name) {
        mutableStateOf(TextFieldValue(task?.name.orEmpty()))
    }
    var taskDescription by remember(task?.description) {
        mutableStateOf(TextFieldValue(task?.description.orEmpty()))
    }
    var selectedDateTime by remember(task?.dueDate) {
        mutableStateOf(task?.dueDate)
    }
    val context = LocalContext.current

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val cal = Calendar.getInstance().apply { set(year, month, day) }
                showTimePicker(context, cal) { timeCal ->
                    selectedDateTime = timeCal.timeInMillis
                }
            },
            Calendar.getInstance().get(Calendar.YEAR),
            Calendar.getInstance().get(Calendar.MONTH),
            Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        )
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = stringResource(if (task == null) R.string.new_task else R.string.edit_task),
            fontSize = 20.sp,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = taskName,
            onValueChange = { taskName = it },
            label = { Text(stringResource(R.string.task_name), color = Color.White) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.White)
        )

        OutlinedTextField(
            value = taskDescription,
            onValueChange = { taskDescription = it },
            label = { Text(stringResource(R.string.description), color = Color.White) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.White)
        )

        OutlinedTextField(
            value = TextFieldValue(selectedDateTime?.let {
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(it))
            } ?: ""),
            onValueChange = {},
            label = { Text(stringResource(R.string.task_date), color = Color.White) },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { datePickerDialog.show() },
            readOnly = true,
            enabled = false,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.White,
                disabledBorderColor = Color.Gray,
                disabledLabelColor = Color.White
            )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
            ) {
                Text(stringResource(R.string.cancel))
            }
            Button(
                onClick = {
                    if (taskName.text.isNotBlank() && selectedDateTime != null) {
                        val newTask = Task(
                            id = task?.id ?: System.currentTimeMillis(),
                            name = taskName.text,
                            description = taskDescription.text,
                            dueDate = selectedDateTime!!
                        )
                        onSave(newTask)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Green)
            ) {
                Text(stringResource(R.string.save))
            }
        }
    }
}
@Composable
fun TaskDetailSheet(
    task: Task,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            stringResource(R.string.task_details),
            fontSize = 20.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(task.name, fontSize = 18.sp, color = Color.White)
        if (task.description.isNotBlank()) {
            Text(task.description, color = Color.White.copy(0.7f), fontSize = 14.sp)
        }
        Text(
            SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(task.dueDate)),
            color = Color.Cyan,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = onEdit,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
            ) {
                Text(stringResource(R.string.edit_contact))
            }
            Button(
                onClick = onDelete,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text(stringResource(R.string.delete))
            }
            Button(onClick = onClose) {
                Text(stringResource(R.string.close))
            }
        }
    }
}
@Composable
fun CalendarView(
    tasks: List<Task>,
    onDateSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentMonth = remember { mutableStateOf(Calendar.getInstance()) }
    val selectedDate = remember { mutableStateOf<Long?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF1E1E1E))
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF2D2D2D))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                currentMonth.value.add(Calendar.MONTH, -1)
            }) {
                Icon(Icons.Default.ArrowBack, tint = Color.White, contentDescription = stringResource(R.string.back))
            }

            Text(
                text = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                    .format(currentMonth.value.time),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            IconButton(onClick = {
                currentMonth.value.add(Calendar.MONTH, 1)
            }) {
                Icon(Icons.Default.ArrowForward, tint = Color.White, contentDescription = stringResource(R.string.forward))
            }
        }

        val daysOfWeek = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            daysOfWeek.forEach { day ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(day, color = Color.White.copy(0.7f), fontSize = 12.sp)
                }
            }
        }

        val firstDay = currentMonth.value.clone() as Calendar
        firstDay.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOfWeek = (firstDay.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Пн = 0
        val daysInMonth = currentMonth.value.getActualMaximum(Calendar.DAY_OF_MONTH)

        var dayCounter = 1
        for (week in 0 until 6) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                for (dayOfWeek in 0 until 7) {
                    val day = if (week == 0 && dayOfWeek < firstDayOfWeek) {
                        null
                    } else if (dayCounter > daysInMonth) {
                        null
                    } else {
                        dayCounter++
                    }

                    val calendarForDay = currentMonth.value.clone() as Calendar
                    if (day != null) {
                        calendarForDay.set(Calendar.DAY_OF_MONTH, day)
                    }

                    val dateMillis = calendarForDay.timeInMillis
                    val hasTask = day?.let {
                        tasks.any { task ->
                            val taskCal = Calendar.getInstance().apply { timeInMillis = task.dueDate }
                            taskCal.get(Calendar.YEAR) == currentMonth.value.get(Calendar.YEAR) &&
                                    taskCal.get(Calendar.MONTH) == currentMonth.value.get(Calendar.MONTH) &&
                                    taskCal.get(Calendar.DAY_OF_MONTH) == day
                        }
                    } ?: false

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    selectedDate.value == dateMillis -> Color(0xFF6200EE)
                                    hasTask -> Color(0xFF3700B3)
                                    else -> Color.Transparent
                                }
                            )
                            .clickable(enabled = day != null) {
                                day?.let {
                                    calendarForDay.set(Calendar.DAY_OF_MONTH, it)
                                    selectedDate.value = calendarForDay.timeInMillis
                                    onDateSelected(calendarForDay.timeInMillis)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        day?.let {
                            Text(
                                text = it.toString(),
                                color = if (selectedDate.value == dateMillis) Color.White else Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            if (dayCounter > daysInMonth) break
        }
    }
}

@Composable
fun TaskItem(task: Task, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D2D))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(task.name, fontWeight = FontWeight.Bold, color = Color.White)
            if (task.description.isNotBlank()) {
                Text(task.description, color = Color.White.copy(0.7f), fontSize = 14.sp)
            }
            Text(
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(task.dueDate)),
                color = Color.Cyan,
                fontSize = 12.sp
            )
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskBottomSheetContent(onDismiss: () -> Unit, onTaskSaved: (Task) -> Unit) {
    var taskName by remember { mutableStateOf(TextFieldValue("")) }
    var taskDescription by remember { mutableStateOf(TextFieldValue("")) }
    var selectedDateTime by remember { mutableStateOf<Long?>(null) }
    val dateTimeText = selectedDateTime?.let {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(it))
    } ?: ""

    val context = LocalContext.current

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val cal = Calendar.getInstance().apply { set(year, month, day) }
                showTimePicker(context, cal) { timeCal ->
                    selectedDateTime = timeCal.timeInMillis
                }
            },
            Calendar.getInstance().get(Calendar.YEAR),
            Calendar.getInstance().get(Calendar.MONTH),
            Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(stringResource(R.string.new_task), fontSize = 20.sp, color = Color.White, modifier = Modifier.padding(bottom = 16.dp))

        OutlinedTextField(
            value = taskName,
            onValueChange = { taskName = it },
            label = { Text(stringResource(R.string.task_name), color = Color.White) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.White)
        )

        OutlinedTextField(
            value = taskDescription,
            onValueChange = { taskDescription = it },
            label = { Text(stringResource(R.string.description), color = Color.White) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.White)
        )

        OutlinedTextField(
            value = TextFieldValue(dateTimeText),
            onValueChange = {},
            label = { Text(stringResource(R.string.task_date), color = Color.White) },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { datePickerDialog.show() },
            readOnly = true,
            enabled = false,
            textStyle = TextStyle(color = Color.White),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.White,
                disabledBorderColor = Color.Gray,
                disabledLabelColor = Color.White
            )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)) {
                Text(stringResource(R.string.cancel), color = Color.White)
            }
            Button(
                onClick = {
                    if (taskName.text.isNotBlank() && selectedDateTime != null) {
                        val task = Task(
                            id = System.currentTimeMillis(),
                            name = taskName.text,
                            description = taskDescription.text,
                            dueDate = selectedDateTime!!
                        )
                        onTaskSaved(task)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Green)
            ) {
                Text(stringResource(R.string.save), color = Color.White)
            }
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val intent = Intent(context, PersonListActivity::class.java)
                    context.startActivity(intent)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
            ) {
                Text(stringResource(R.string.contacts), color = Color.White, fontSize = 18.sp)
            }
        }
    }
}
@Composable
fun ContactItem(name: String, drawableRes: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = name,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.LightGray)
        )
        Text(text = name, color = Color.White, fontSize = 14.sp)
    }
}
@Composable
fun InstalledAppsRow() {
    val context = LocalContext.current
    val packageManager = context.packageManager

    val installedApps = remember {
        packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        installedApps.take(6).forEach { appInfo ->
            AppItem(appInfo.packageName)
        }
    }
}

@Composable
fun AppItem(packageName: String) {
    val context = LocalContext.current
    val packageManager = context.packageManager

    val (icon, label) = remember(packageName) {
        try {
            val drawable = packageManager.getApplicationIcon(packageName)
            val appLabel = packageManager.getApplicationLabel(
                packageManager.getApplicationInfo(packageName, 0)
            ).toString()
            drawable to appLabel
        } catch (e: PackageManager.NameNotFoundException) {
            null to null
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (icon != null) {
            Image(
                painter = rememberDrawablePainter(drawable = icon),
                contentDescription = label ?: "App Icon",
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        val intent = packageManager.getLaunchIntentForPackage(packageName)
                        if (intent != null) context.startActivity(intent)
                    }
            )
            Text(
                text = label ?: "",
                color = Color.White,
                fontSize = 12.sp,
                maxLines = 1
            )
        } else {
            Image(
                painter = painterResource(id = android.R.drawable.sym_def_app_icon),
                contentDescription = "App not found",
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(20.dp))
            )
        }
    }
}

private fun showTimePicker(context: Context, calendar: Calendar, onTimeSelected: (Calendar) -> Unit) {
    TimePickerDialog(
        context,
        { _, hour, minute ->
            calendar.set(Calendar.HOUR_OF_DAY, hour)
            calendar.set(Calendar.MINUTE, minute)
            onTimeSelected(calendar)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    ).show()
}

@Preview(showBackground = true)
@Composable
fun TaskBottomSheetContentPreview() {
    MyApplication3Theme(darkTheme = true) {
        TaskBottomSheetContent(
            onDismiss = {},
            onTaskSaved = { /* nothing */ }
        )
    }
}

    @Composable
fun ContactsRow() {
    val context = LocalContext.current
    val contacts = remember { mutableStateOf(listOf<Pair<String, String>>()) } // (имя, id)

    val permission = Manifest.permission.READ_CONTACTS
    val hasPermission = remember {
        ContextCompat.checkSelfPermission(context, permission) ==
                PackageManager.PERMISSION_GRANTED
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            contacts.value = getContacts(context)
        }
    }

    LaunchedEffect(Unit) {
        if (hasPermission) {
            contacts.value = getContacts(context)
        } else {
            launcher.launch(permission)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        contacts.value.take(3).forEach { (name, _) ->
            ContactItem(name = name, drawableRes = android.R.drawable.ic_menu_call)
        }
    }}


fun getContacts(context: Context): List<Pair<String, String>> {
    val contacts = mutableListOf<Pair<String, String>>()
    val cursor = context.contentResolver.query(
        ContactsContract.Contacts.CONTENT_URI,
        arrayOf(ContactsContract.Contacts._ID, ContactsContract.Contacts.DISPLAY_NAME_PRIMARY),
        null, null, null
    )
    cursor?.use {
        while (it.moveToNext()) {
            val id = it.getString(0)
            val name = it.getString(1)
            contacts.add(name to id)
        }
    }
    return contacts
}
