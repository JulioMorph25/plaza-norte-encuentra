package pe.edu.upc.plazanorte

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class PlazaMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        val report = message.data["reportId"] ?: return
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("matches", "Posibles coincidencias", NotificationManager.IMPORTANCE_DEFAULT))
        val intent = Intent(this, MainActivity::class.java).putExtra("reportId", report)
        val pending = PendingIntent.getActivity(this, report.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val logo = BitmapFactory.decodeResource(resources, R.drawable.icono_plaza_norte_encuentra, BitmapFactory.Options().apply { inSampleSize = 8 })
        val notice = NotificationCompat.Builder(this, "matches").setSmallIcon(R.drawable.ic_logo).setLargeIcon(logo).setContentTitle("Plaza Norte Encuentra").setContentText("Hay una novedad en uno de tus reportes.").setContentIntent(pending).setAutoCancel(true).build()
        NotificationManagerCompat.from(this).notify(report.hashCode(), notice)
    }
}
