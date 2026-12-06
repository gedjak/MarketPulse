package com.example.marketpulse
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun StockRow(stock: Stock, livePrice: Double?, liveChange: Double?, onRemove: () -> Unit) {
    val changeColor = if ((liveChange ?: 0.0) >= 0) {
        colorResource(R.color.my_green)
    } else {

        colorResource(R.color.my_red)
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column (
            modifier = Modifier.width(100.dp)
        ){
            Text(
                text = stock.symbol,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stock.companyName,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Column (
            modifier = Modifier.width(100.dp),
            horizontalAlignment = Alignment.End){
            Text(
                text = if (livePrice != null) {
                    String.format(Locale.US,  "$%.2f", livePrice)
                } else { "-" }
                )
            Text(
                text = if (liveChange != null) {
                    String.format(Locale.US, "%+.2f%%", liveChange)
                } else{"-"},
                color = changeColor
            )
        }
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Remove ${stock.symbol}",
                tint = Color(0x6F493535)
            )
        }
    }
}