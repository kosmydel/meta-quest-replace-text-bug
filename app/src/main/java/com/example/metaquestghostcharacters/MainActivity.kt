package com.example.metaquestghostcharacters

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.metaquestghostcharacters.ui.theme.MetaQuestGhostCharactersTheme

private const val TAG = "QuestIMERepro"

/**
 * Sanitize function matching the React Native reproduction.
 * Lowercases, replaces whitespace/hyphens/tildes with single hyphen,
 * strips leading hyphens, removes special characters.
 */
private fun sanitize(text: String): String {
    return text
        .replace(Regex("[\\s\\-~]+"), "-")
        .replace(Regex("^-+"), "")
        .replace(Regex("""[\\'"!#$%&()*+,./:;<=>?@\[\]^`{|}~]"""), "")
        .lowercase()
}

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
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Quest IME Ghost Character Repro",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Text(
            text = "CASE 1: OutlinedTextField + sanitize",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(4.dp))
        SanitizedMaterialTextField()

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "CASE 2: BasicTextField + sanitize",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(4.dp))
        SanitizedBasicTextField()

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "CASE 3: OutlinedTextField (no sanitize, control)",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(4.dp))
        PlainMaterialTextField()

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Type \"Test channel\" in each field on Meta Quest.\n" +
                    "Cases 1 & 2 sanitize input (lowercase, spaces→hyphens).\n" +
                    "Case 3 is a control with no transformation.\n\n" +
                    "Expected: only cases 1 & 2 show ghost characters.\n" +
                    "Check Logcat for tag \"$TAG\".",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 20.sp
        )
    }
}

/**
 * Case 1: Material3 OutlinedTextField with controlled value + sanitization.
 * On Quest, the IME composing buffer is not cleared when onValueChange
 * sets a sanitized (different) string, causing ghost character accumulation.
 */
@Composable
fun SanitizedMaterialTextField() {
    var value by remember { mutableStateOf("") }

    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            Log.d(TAG, "Case1 raw=\"$raw\" (${raw.length}) current=\"$value\" (${value.length})")
            val sanitized = sanitize(raw)
            Log.d(TAG, "Case1 sanitized=\"$sanitized\" changed=${sanitized != raw}")
            value = sanitized
        },
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Type here (Material + sanitize)") },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            autoCorrectEnabled = false
        ),
        visualTransformation = VisualTransformation.None,
        singleLine = true
    )
}

/**
 * Case 2: Foundation BasicTextField with controlled value + sanitization.
 * Same bug mechanism, different composable to verify it's not Material-specific.
 */
@Composable
fun SanitizedBasicTextField() {
    var value by remember { mutableStateOf("") }

    BasicTextField(
        value = value,
        onValueChange = { raw ->
            Log.d(TAG, "Case2 raw=\"$raw\" (${raw.length}) current=\"$value\" (${value.length})")
            val sanitized = sanitize(raw)
            Log.d(TAG, "Case2 sanitized=\"$sanitized\" changed=${sanitized != raw}")
            value = sanitized
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        textStyle = TextStyle(fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            autoCorrectEnabled = false
        ),
        visualTransformation = VisualTransformation.None,
        singleLine = true,
        decorationBox = { innerTextField ->
            OutlinedCard(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)) {
                    if (value.isEmpty()) {
                        Text(
                            "Type here (Basic + sanitize)",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                    innerTextField()
                }
            }
        }
    )
}

/**
 * Case 3: Control — no sanitization. Text passes through unchanged.
 * Should NOT exhibit ghost characters because onValueChange returns the
 * same string the IME sent, so there's no composing buffer mismatch.
 */
@Composable
fun PlainMaterialTextField() {
    var value by remember { mutableStateOf("") }

    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            Log.d(TAG, "Case3 raw=\"$raw\" (${raw.length}) current=\"$value\" (${value.length})")
            value = raw
        },
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Type here (no sanitize, control)") },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            autoCorrectEnabled = false
        ),
        visualTransformation = VisualTransformation.None,
        singleLine = true
    )
}
