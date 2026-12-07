
package com.vinay.myapp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import com.vinay.myapp2.ui.theme.MyApp2Theme
import kotlin.math.ceil

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MyApp2Theme {
                AttendanceScreen()
            }
        }
    }
}

@Composable
fun AttendanceScreen() {

    var totalClasses by remember { mutableStateOf("") }
    var attendedClasses by remember { mutableStateOf("") }

    var attendance by remember { mutableStateOf<Double?>(null) }
    var message by remember { mutableStateOf("") }
    var extraClasses by remember { mutableStateOf<Int?>(null) }

    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Student Attendance Calculator",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Calculate your attendance percentage",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = totalClasses,
            onValueChange = {
                totalClasses = it
                attendance = null
                errorMessage = ""
            },
            label = { Text("Total Classes") },
            placeholder = { Text("Example: 100") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = attendedClasses,
            onValueChange = {
                attendedClasses = it
                attendance = null
                errorMessage = ""
            },
            label = { Text("Attended Classes") },
            placeholder = { Text("Example: 60") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                val total = totalClasses.toIntOrNull()
                val attended = attendedClasses.toIntOrNull()

                if (total == null || attended == null) {
                    errorMessage = "Please enter valid numbers."
                    attendance = null
                    return@Button
                }

                if (total <= 0) {
                    errorMessage = "Total classes must be greater than zero."
                    attendance = null
                    return@Button
                }

                if (attended < 0 || attended > total) {
                    errorMessage = "Attended classes cannot exceed total classes."
                    attendance = null
                    return@Button
                }

                val percentage = attended.toDouble() / total * 100

                attendance = percentage

                if (percentage >= 75.0) {
                    message = "Congratulations! You are eligible."
                    extraClasses = 0
                } else {
                    message = "You are currently not eligible."

                    val required = ceil(
                        (0.75 * total - attended) / 0.25
                    ).toInt()

                    extraClasses = required
                }

                errorMessage = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate Attendance")
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }

        if (attendance != null) {

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Your Attendance",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = String.format("%.2f%%", attendance),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = message,
                        fontWeight = FontWeight.Bold,
                        color = if (attendance!! >= 75.0)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.error
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (extraClasses != null && extraClasses!! > 0) {
                        Text(
                            text = "Attend ${extraClasses} more consecutive classes without absence to reach 75%."
                        )
                    } else {
                        Text(
                            text = "You have achieved the required 75% attendance."
                        )
                    }
                }
            }
        }
    }
}
