package example.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * BEFORE: wrong on purpose. It looks fine in a preview at the default text size.
 *
 * Fixed heights, one-line text, two buttons that must share a row, no scrolling, grey text
 * that is hard to read, a small "heart" without a name, and Material's default look.
 */
@Composable
fun BookPageBefore(text: BookText) {
    MaterialTheme {
        Column(
            Modifier.fillMaxSize().background(Color.White).padding(16.dp),
            Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(24.dp))
            Card(Modifier.fillMaxWidth().height(120.dp)) {
                Row(Modifier.padding(12.dp), Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(64.dp, 96.dp).background(Color.LightGray))
                    Column(Modifier.weight(1f)) {
                        Text(text.title, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(text.author, fontSize = 14.sp, color = Color.Gray)
                        Text(text.copies, fontSize = 12.sp, color = Color.Gray)
                    }
                    Text("♡", Modifier.size(24.dp).clickable {})
                }
            }
            Row(Modifier.height(48.dp), Arrangement.spacedBy(24.dp)) {
                text.facts.forEach { (name, value) ->
                    Column {
                        Text(name, fontSize = 12.sp, color = Color.Gray)
                        Text(value, fontSize = 14.sp)
                    }
                }
            }
            Text(text.about, Modifier.height(80.dp), fontSize = 14.sp)
            Row(Modifier.fillMaxWidth().height(48.dp), Arrangement.spacedBy(8.dp)) {
                OutlinedButton({}, Modifier.weight(1f)) { Text(text.sample, maxLines = 1) }
                Button({}, Modifier.weight(1f)) { Text(text.borrow, maxLines = 1) }
            }
        }
    }
}
