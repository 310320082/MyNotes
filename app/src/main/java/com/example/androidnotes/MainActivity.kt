package com.example.androidnotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import android.app.DatePickerDialog
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.androidnotes.data.NoteBase
import com.example.androidnotes.ui.theme.AndroidNotesTheme
import kotlinx.coroutines.selects.SelectClause
import java.util.Calendar
import android.app.TimePickerDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.Manifest
import android.R.attr.data
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

import android.provider.Settings


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "reminders"


            val channelName = "Напоминания"
            val importance = NotificationManager.IMPORTANCE_DEFAULT


            val channel = NotificationChannel(
                channelId,
                channelName,
                importance
            )
            val notificationManager =
                getSystemService(NotificationManager::class.java)

            notificationManager.createNotificationChannel(channel)

        }
        val noteBase = NoteBase.getDataBace(applicationContext)
        val scheduler = notificationsettings(applicationContext)
        val factory = NoteFactoria (database = noteBase, scheduler=scheduler )
        val noteViewModel = ViewModelProvider(this, factory)
            .get(NoteViewModel::class.java)
        enableEdgeToEdge()
        setContent {
            AndroidNotesTheme {
                val context = LocalContext.current
                var notificationPermissionGranted by remember {
                    mutableStateOf(
                        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                    )
                }
                val notificationPermissionLauncher =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        notificationPermissionGranted = granted
                    }
                val notes by noteViewModel.allNote.collectAsState()
                var calendarData by remember {
                    mutableStateOf<Calendar?>(null)
                }
                var Time by remember {
                    mutableStateOf<Long?>(null)
                }
                var createWindow by remember {
                    mutableStateOf(false)
                }
                var deleteMode by remember {
                    mutableStateOf(false)
                }
                var noteTitle by remember {
                    mutableStateOf("")
                }
                var noteText by remember {
                    mutableStateOf("")
                }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (createWindow) {

                        Column(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = "Создание заметки",
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(top = 60.dp),
                                fontSize = 30.sp
                            )

                            TextField(
                                value = noteTitle,
                                onValueChange = { noteTitle = it },
                                label = { Text("Заголовок заметки") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 40.dp)
                            )
                            TextField(
                                value = noteText,
                                onValueChange = { noteText = it },
                                label = { Text(" текст") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 20.dp)
                            )
                            rectangleButton(
                                text = "Выбрать время"
                            ) {val calendar = Calendar.getInstance()

                                DatePickerDialog(
                                    context,
                                    { _, year, month, dayOfMonth ->

                                        val date = Calendar.getInstance()

                                        date.set(
                                            year,
                                            month,
                                            dayOfMonth
                                        )

                                        calendarData = date
                                        TimePickerDialog(
                                            context,
                                            { _, hourOfDay, minute ->

                                                date.set(Calendar.HOUR_OF_DAY, hourOfDay)
                                                date.set(Calendar.MINUTE, minute)
                                                date.set(Calendar.SECOND, 0)
                                                date.set(Calendar.MILLISECOND, 0)

                                                Time = date.timeInMillis
                                            },
                                            date.get(Calendar.HOUR_OF_DAY),
                                            date.get(Calendar.MINUTE),
                                            true
                                        ).show()

                                    },
                                    calendar.get(Calendar.YEAR),
                                    calendar.get(Calendar.MONTH),
                                    calendar.get(Calendar.DAY_OF_MONTH)
                                ).show()
                                }
                            Spacer(modifier = Modifier.weight(1f))
                            Button(
                                onClick = {
                                    val selectedTime = Time

                                    if (!notificationPermissionGranted) {
                                        notificationPermissionLauncher.launch(
                                            Manifest.permission.POST_NOTIFICATIONS
                                        )
                                    } else {
                                        if (selectedTime != null) {
                                            noteViewModel.saveNote(
                                                noteTitle,
                                                noteText,
                                                selectedTime
                                            )

                                            createWindow = false
                                        }
                                    }
                                }, modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 50.dp, start = 16.dp, end = 16.dp)
                            ) {
                                Text(
                                    text = "Сохранить"
                                )
                            }
                        }
                }else {
                Column(modifier = Modifier.padding(innerPadding)) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = "Мои заметки",
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 20.dp),
                            fontSize = 34.sp


                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 100.dp,top = 120.dp)
                        ) {
                            items(notes) { note ->

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = deleteMode) {
                                            noteViewModel.deletNote(note)
                                        }
                                        .padding(16.dp)
                                )  {
                                    Text(
                                        text = note.title,
                                        fontSize = 20.sp
                                    )

                                    Text(
                                        text = note.text
                                    )
                                }
                            }
                        }
                        MyButton("-", 45, Modifier.align(Alignment.BottomStart), onClick = {
                            deleteMode = !deleteMode
                        })
                        MyButton("+", 45, Modifier.align(Alignment.BottomEnd), onClick = {
                            if (scheduler.checkingAlarmSettings()) {

                                createWindow = true

                            }else{
                                val request = Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                                ).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }

                                context.startActivity(request)

                            }
                        })
                    }
                }
            }
            }
        }
    }
}



@Composable
fun MyButton(text: String,textSize: Int, modifier: Modifier = Modifier,onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
            .size(width = 120.dp, height = 90.dp)
            .padding(bottom = 15.dp, start = 25.dp, end = 20.dp)
    ) {
        Text(
            text = text,
            fontSize = textSize.sp
        )

    }
}}
@Composable
fun rectangleButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp,vertical = 16.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            fontSize = 18.sp
        )
    }
}




