package com.example.lutest

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.lifecycleScope
import com.example.lutest.ui.theme.LUTestTheme
import com.example.lutest.ui.theme.Pink40
import com.example.lutest.ui.theme.Pink80
import com.example.lutest.ui.theme.Purple80
import com.example.lutest.ui.theme.PurpleGrey40
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var notificationManager: NotificationManager? = null

    private var singlePermissionActivityResultLauncher: ActivityResultLauncher<String>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LUTestTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        SnackbarNotificationManager.initialize(this,notificationManager!!)
        singlePermissionActivityResultLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if(granted)
                startNotifying()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            singlePermissionActivityResultLauncher?.launch(Manifest.permission.POST_NOTIFICATIONS)
        if(checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED)
            startNotifying()
    }

    private fun startNotifying(){
        //статусы: orderPaid, orderAccepted, supplierNear, orderStarted (loading), orderDelivering, supplierNearB (???), orderFinished, orderCompleted
        lifecycleScope.launch {
            delay(5000)
            updateAndShowNotification("Поиск исполнителя", "Ищем исполнителя на ваш заказ", 0, progressIndeterminate = true) // orderPaid
            delay(5000)
            updateAndShowNotification("Заказ принят", "Водитель принял заказ и выезжает", 0) // orderAccepted
            delay(15000)
            updateAndShowNotification("Водитель рядом", "Водитель уже подъезжает к вам", 15) // supplierNear (или через 5-10 мин)
            delay(10000)
            updateAndShowNotification("Погрузка", "Водитель принял ваш автомобиль", 30) // orderStarted
            delay(10000)
            updateAndShowNotification("Готово к доставке", "Водитель погрузил ваш автомобиль", 50) // orderDelivering
            delay(10000)
            updateAndShowNotification("Доставка", "Водитель доставляет ваш автомобиль", 75) // подвинуться сюда через 5-10 мин после предыдущего
            delay(10000)
            updateAndShowNotification("Доставлено", "Водитель доставил ваш автомобиль", 100) // orderFinished
            delay(10000)
            updateAndShowNotification("Завершено", "Водитель завершил заказ", 100) // orderCompleted, менять иконку эвика на галочку (тип выполнено)
            delay(5000)
            // notificationManager?.cancel(1) todo close and rate actions instead force cancel
        }
    }
    private fun updateAndShowNotification(title: String, content: String, progress: Int, progressIndeterminate: Boolean = false) {
        val progressStyle = NotificationCompat.ProgressStyle()
            .setProgressSegments(
                listOf(
                    NotificationCompat.ProgressStyle.Segment(30).setColor(Pink80.toArgb()),
                    NotificationCompat.ProgressStyle.Segment(20).setColor(Pink40.toArgb()),
                    NotificationCompat.ProgressStyle.Segment(50).setColor(Purple80.toArgb())
                )
            )
            .setProgressPoints(
                listOf(
                    NotificationCompat.ProgressStyle.Point(30).setColor(Pink80.toArgb()),
                    NotificationCompat.ProgressStyle.Point(50).setColor(Pink40.toArgb()),
                    NotificationCompat.ProgressStyle.Point(100).setColor(Purple80.toArgb()),
                )
            )
            .setProgressTrackerIcon(
                IconCompat.createWithResource(
                    this, R.drawable.im_truck
                )
            )
            .setProgress(progress)
            .setProgressIndeterminate(progressIndeterminate)


        val notification = NotificationCompat.Builder(this, "defaultChannel")
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_launcher_background)
            .setLargeIcon(
                Icon.createWithResource(
                    this, R.drawable.ic_launcher_foreground
                )
            )
            .setOngoing(true)
            .setRequestPromotedOngoing(true)
            .setStyle(progressStyle)
            .build()


        val mChannel = NotificationChannel(
            "defaultChannel",
            "channel",
            NotificationManager.IMPORTANCE_HIGH
        )
        notificationManager?.createNotificationChannel(mChannel)
        notificationManager?.notify(1, notification)
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    LUTestTheme {
        Greeting("Android")
    }
}