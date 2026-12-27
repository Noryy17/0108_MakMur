package com.makmur.app.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.makmur.app.ui.format.formatRupiah
import com.makmur.app.ui.format.formatShortDate
import com.makmur.app.ui.theme.Green
import com.makmur.app.ui.theme.PriceOrange

@Composable
fun PriceText(price: Long, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.titleMedium) =
    Text(formatRupiah(price), style = style, color = PriceOrange, maxLines = 1, modifier = modifier)

@Composable
fun CheckedText(verifiedAt: String) =
    Text("Dicek " + formatShortDate(verifiedAt), style = MaterialTheme.typography.labelSmall, color = Green)

// Satu baris menu: piring, nama, keterangan, lalu harga. index menentukan warna alasnya.
@Composable
fun MenuRow(
    name: String, photoUrl: String?, price: Long, index: Int, modifier: Modifier = Modifier,
    details: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxWidth().padding(vertical = 13.dp)
    ) {
        PlateTile(photoUrl, blockColor(index), Modifier.size(76.dp), RoundedCornerShape(18.dp))
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleMedium)
            details()
        }
        PriceText(price)
    }
}
