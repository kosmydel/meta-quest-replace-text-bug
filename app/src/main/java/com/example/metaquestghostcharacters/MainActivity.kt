package com.example.metaquestghostcharacters

import android.content.Context
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.metaquestghostcharacters.ui.theme.MetaQuestGhostCharactersTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MetaQuestGhostCharactersTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ReproScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ReproScreen(modifier: Modifier = Modifier) {
    var editTextRef by remember { mutableStateOf<EditText?>(null) }
    var workaroundEnabled by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Button(
            onClick = {
                val et = editTextRef ?: return@Button
                et.text.replace(0, et.text.length, "hello world")
                et.setSelection(et.text.length)

                if (workaroundEnabled) {
                    val imm = et.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.restartInput(et)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Replace content with \"hello world\"")
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Workaround (restartInput)", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = workaroundEnabled, onCheckedChange = { workaroundEnabled = it })
        }

        AndroidView(
            factory = { ctx ->
                EditText(ctx).apply {
                    hint = "Type here, then tap the button above"
                    minLines = 4
                    setTextColor(android.graphics.Color.BLACK)
                    setHintTextColor(android.graphics.Color.GRAY)
                    setBackgroundColor(android.graphics.Color.WHITE)
                    setPadding(16, 16, 16, 16)
                    editTextRef = this
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Text(
            text = "Steps:\n" +
                    "1. Type some text using the Quest virtual keyboard.\n" +
                    "2. Tap the button — content becomes \"hello world\".\n" +
                    "3. Type one more character.\n\n" +
                    "Expected: appends to \"hello world\".\n" +
                    "Bug: text reverts to pre-replace content.",
            style = MaterialTheme.typography.bodySmall,
            lineHeight = 20.sp,
        )
    }
}
