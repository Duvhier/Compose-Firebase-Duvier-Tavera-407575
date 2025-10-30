package com.example.compossefirebase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DatabaseReference

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        setContent {
            FirebaseFormApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirebaseFormApp() {
    // Inicializar Realtime Database
    val database = FirebaseDatabase.getInstance()
    // Usa tu URL personalizada
    val databaseRef = database.getReferenceFromUrl("https://compossefirebase-default-rtdb.firebaseio.com/")

    var name by remember { mutableStateOf(TextFieldValue("")) }
    var grade by remember { mutableStateOf(TextFieldValue("")) }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Formulario Firebase", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = grade,
            onValueChange = { grade = it },
            label = { Text("Calificación") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (name.text.isNotEmpty() && grade.text.isNotEmpty()) {
                    // Crear un objeto de datos
                    val studentData = mapOf(
                        "name" to name.text,
                        "grade" to grade.text
                    )

                    // Guardar en Realtime Database
                    val newStudentRef = databaseRef.child("students").push()
                    newStudentRef.setValue(studentData)
                        .addOnSuccessListener {
                            message = "✅ Registro guardado con éxito!"
                            name = TextFieldValue("")
                            grade = TextFieldValue("")
                        }
                        .addOnFailureListener { error ->
                            message = "❌ Error: ${error.message}"
                        }
                } else {
                    message = "⚠️ Por favor completa todos los campos"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar en Firebase")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mostrar mensaje
        if (message.isNotEmpty()) {
            Text(
                text = message,
                color = when {
                    message.contains("✅") -> MaterialTheme.colorScheme.primary
                    message.contains("❌") -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}