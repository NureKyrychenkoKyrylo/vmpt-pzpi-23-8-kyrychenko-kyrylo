package com.example.pz3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pz3.ui.theme.Pz3Theme
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Pz3Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PracticalWorkApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun PracticalWorkApp(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Практичне заняття 3",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        DifferenceTask()
        GuessNumberGame()
    }
}

@Composable
fun DifferenceTask() {
    var firstNumber by remember { mutableStateOf("") }
    var secondNumber by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Різниця двох чисел",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = firstNumber,
                onValueChange = { firstNumber = it },
                label = { Text("Перше число") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = secondNumber,
                onValueChange = { secondNumber = it },
                label = { Text("Друге число") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val first = firstNumber.toDoubleOrNull()
                    val second = secondNumber.toDoubleOrNull()

                    result = if (first == null || second == null) {
                        "Введіть два числа"
                    } else {
                        "Різниця: ${first - second}"
                    }
                }
            ) {
                Text("Обчислити")
            }

            Text(result)
        }
    }
}

@Composable
fun GuessNumberGame() {
    var secretNumber by remember { mutableIntStateOf(Random.nextInt(1, 101)) }
    var userNumber by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Вгадайте число від 1 до 100") }
    var attempts by remember { mutableIntStateOf(0) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Гра «Вгадай число»",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = userNumber,
                onValueChange = { userNumber = it },
                label = { Text("Ваше число") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val guess = userNumber.toIntOrNull()

                    if (guess == null) {
                        message = "Введіть ціле число"
                    } else {
                        attempts += 1
                        message = when {
                            guess < secretNumber -> "Загадане число більше"
                            guess > secretNumber -> "Загадане число менше"
                            else -> "Ви вгадали за $attempts спроб!"
                        }
                    }
                }
            ) {
                Text("Перевірити")
            }

            Button(
                onClick = {
                    secretNumber = Random.nextInt(1, 101)
                    userNumber = ""
                    attempts = 0
                    message = "Нова гра. Вгадайте число від 1 до 100"
                }
            ) {
                Text("Нова гра")
            }

            Text(message)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PracticalWorkPreview() {
    Pz3Theme {
        PracticalWorkApp()
    }
}
