package pe.edu.upc.plazanorte.presentation.common

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pe.edu.upc.plazanorte.domain.model.*
import pe.edu.upc.plazanorte.domain.repository.*
import pe.edu.upc.plazanorte.domain.usecase.*
import pe.edu.upc.plazanorte.domain.validation.*
import java.net.URL

import pe.edu.upc.plazanorte.ui.theme.*

@Composable fun Fotografia(source: String, modifier: Modifier = Modifier, description: String = "Fotografía del objeto") {
    val bitmap by produceState<ImageBitmap?>(null, source) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                when {
                    source.startsWith("https://") -> URL(source).openConnection().apply { connectTimeout = 10000; readTimeout = 10000 }.getInputStream().use { BitmapFactory.decodeStream(it, null, options) }
                    source.startsWith("/") || source.startsWith("file:") -> BitmapFactory.decodeFile(source.removePrefix("file://"), options)
                    else -> null
                }?.asImageBitmap()
            }.getOrNull()
        }
    }
    Surface(modifier, color = Mist, shape = RoundedCornerShape(14.dp)) {
        if (bitmap != null) Image(bitmap!!, description, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        else Box(contentAlignment = Alignment.Center) {
            Icon(when { source.contains("wallet") -> Icons.Outlined.AccountBalanceWallet; source.contains("headphones") -> Icons.Outlined.Headphones; source.contains("jacket") -> Icons.Outlined.Checkroom; else -> Icons.Outlined.Backpack }, description, Modifier.size(42.dp), tint = Blue)
        }
    }
}
