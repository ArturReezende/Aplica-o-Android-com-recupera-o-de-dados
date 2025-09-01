package com.example.desenvolvimentoaplicacaoandroid

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.desenvolvimentoaplicacaoandroid.ui.theme.DesenvolvimentoAplicacaoAndroidTheme
import org.json.JSONObject
import java.io.File


class MainActivity : ComponentActivity() {

    private val filename = "data.json"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DesenvolvimentoAplicacaoAndroidTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        HomeScreen(navController)
                    }
                    composable("data") {
                        DataScreen(navController, ::saveData, ::loadData)
                    }
                }
            }
        }
    }

    fun saveData(jsonObject: JSONObject) {
        openFileOutput(filename, Context.MODE_PRIVATE).use { output ->
            output.write(jsonObject.toString().toByteArray())
        }
    }

    fun loadData(): JSONObject? {
        return try {
            val file = File(filesDir, filename)
            if (!file.exists()) return null
            val text = file.readText()
            JSONObject(text)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

@Composable
fun HomeScreen(navController: NavHostController) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = { navController.navigate("data") }) {
            Text(
                text = stringResource(id = R.string.hello_world),
                fontSize = 30.sp
            )
        }
    }
}


@Composable
fun DataScreen(
    navController: NavHostController,
    saveData: (JSONObject) -> Unit,
    loadData: () -> JSONObject?
) {
    var nome by remember { mutableStateOf(TextFieldValue("")) }
    var idade by remember { mutableStateOf(TextFieldValue("")) }
    var jsonData by remember { mutableStateOf("") }

    // estrutura de coluna
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // campo para preechimento de nome
        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text("Nome") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // campo para preencimento de idade
        OutlinedTextField(
            value = idade,
            onValueChange = { idade = it },
            label = { Text("Idade") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // botão de  salvar
        Button(onClick = {
            val data = JSONObject()
            data.put("nome", nome.text)
            data.put("idade", idade.text.toIntOrNull() ?: 0)
            saveData(data)
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Salvar Dados")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // botão  de carregar
        Button(onClick = {
            val data = loadData()
            jsonData = data?.toString(4) ?: "Nenhum dado encontrado"
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Carregar Dados")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // mostrar dados carregados abaixo dos inputs
        Text(
            text = jsonData,
            fontSize = 18.sp
        )
    }
}
