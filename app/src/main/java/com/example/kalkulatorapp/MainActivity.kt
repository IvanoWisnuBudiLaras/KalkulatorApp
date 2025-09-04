package com.example.kalkulatorapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp // Diperlukan untuk padding(16.dp)
import com.example.kalkulatorapp.ui.theme.KalkulatorAppTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items // Ditambahkan jika belum ada secara eksplisit untuk items di LazyColumn
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KalkulatorAppTheme{
                CalculatorApp()
            }
        }
    }
}

fun Hitung(ekspresi: String): Int {
    var tokens = mutableListOf<String>()
    var num = ""

    while (ekspresi.contains("(") || ekspresi.contains(")")) {
        for(c in ekspresi){
            if (c == '('){
                var d = c
                for(d in ekspresi){
                    if (d.isDigit()){
                        num += d
                    }
                    else if (d == ')'){
                        tokens.add(num)
                        tokens.add(d.toString())
                        num = ""
                        break
                    }
                }
            }
            else if (c.isDigit()){
                num += c
            }
            else {
                tokens.add(num)
                tokens.add(c.toString())
                num = ""
            }
        }

        if(num.isNotEmpty()) tokens.add(num)

        var i = 0
        while (i < tokens.size){
            if (tokens[i] == "^"){
                val a = tokens[i-1].toIntOrNull() ?: 0
                val b = tokens[i+1].toIntOrNull() ?: 0
                if (b == 0) {
                    return 1
                }
                val hasilPangkat = Math.pow(a.toDouble(), b.toDouble()).toInt()
                tokens[i-1] = hasilPangkat.toString()
                tokens.removeAt(i)
                tokens.removeAt(i)
                i--
            }
        }
        i = 0
        while (i < tokens.size){
            if (tokens[i] == "("){
                if (tokens[i + 1] == ")"){
                    tokens.removeAt(i)
                    tokens.removeAt(i)
                    i--
                }
                else{
                     if(tokens[i] == "*" || tokens[i] == "/"){
                        val a = tokens[i-1].toIntOrNull() ?: 0
                        val b = tokens[i+1].toIntOrNull() ?: 1
                        if (b == 0 && tokens[i] == "/") {
                            return 0
                        }
                        val hasilHitung = if (tokens[i] == "*") a * b else if (b != 0) a / b else 0
                        tokens[i-1] = hasilHitung.toString()
                        tokens.removeAt(i)
                        tokens.removeAt(i)
                        i--
                    }
                }
            }
            if(tokens[i] == "*" || tokens[i] == "/"){
                val a = tokens[i-1].toIntOrNull() ?: 0
                val b = tokens[i+1].toIntOrNull() ?: 1
                if (b == 0 && tokens[i] == "/") {
                    return 0
                }
                val hasilHitung = if (tokens[i] == "*") a * b else if (b != 0) a / b else 0
                tokens[i-1] = hasilHitung.toString()
                tokens.removeAt(i)
                tokens.removeAt(i)
                i--
            }
            i++
        }
        var hasilAkhir = tokens[0].toIntOrNull() ?: 0 // Pengaman
        i = 1
        while (i < tokens.size){
            val op = tokens[i]
            val b = tokens[i + 1].toIntOrNull() ?: 0 // Pengaman
            when(op){
                "+" -> hasilAkhir += b
                "-" -> hasilAkhir -= b
            }
            i += 2
        }
        return hasilAkhir
    
    }

    if (tokens.isEmpty() && num.isEmpty()) { // Jika token belum diproses karena tidak ada kurung
        for(c in ekspresi){
            if (c.isDigit()){
                num += c
            }
            else {
                if(num.isNotEmpty()) tokens.add(num)
                tokens.add(c.toString())
                num = ""
            }
        }
        if(num.isNotEmpty()) tokens.add(num)
    }

    // Proses operator *, /, ^ (jika belum ada di dalam while utama karena tidak ada kurung)
    var i = 0
    while (i < tokens.size){
        if (tokens[i] == "^"){
            val a = tokens[i-1].toIntOrNull() ?: 0
            val b = tokens[i+1].toIntOrNull() ?: 0
            if (b == 0) return 1 // Atau handle error
            val hasilPangkat = Math.pow(a.toDouble(), b.toDouble()).toInt()
            tokens[i-1] = hasilPangkat.toString()
            tokens.removeAt(i)
            tokens.removeAt(i)
            i-- // Re-evaluate current index
        }
        i++
    }
    i = 0
    while (i < tokens.size){
        if(tokens[i] == "*" || tokens[i] == "/"){
            val a = tokens[i-1].toIntOrNull() ?: 0
            val b = tokens[i+1].toIntOrNull() ?: 1 // Hindari bagi dengan nol jika angka kedua tidak ada
            if (b == 0 && tokens[i] == "/") return 0 // Atau handle error
            val hasilHitung = if (tokens[i] == "*") a * b else if (b != 0) a / b else 0
            tokens[i-1] = hasilHitung.toString()
            tokens.removeAt(i)
            tokens.removeAt(i)
            i-- // Re-evaluate current index
        }
        i++
    }

    // Proses operator +, - (jika belum ada di dalam while utama)
    if (tokens.isEmpty()) { // Jika setelah semua proses, token masih kosong (misal input hanya "5")
        return ekspresi.toIntOrNull() ?: 0
    }

    var hasilAkhir = tokens[0].toIntOrNull() ?: 0
    i = 1
    while (i < tokens.size){
        val op = tokens[i]
        val b = tokens[i + 1].toIntOrNull() ?: 0
        when(op){
            "+" -> hasilAkhir += b
            "-" -> hasilAkhir -= b
        }
        i += 2
    }
    return hasilAkhir
}

@Composable
fun CalculatorButton(
    text: String? = null, // Buat teks opsional
    icon: @Composable (() -> Unit)? = null, // Tambahkan parameter untuk ikon
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .padding(4.dp)
            .width(64.dp) // Atau gunakan .weight(1f) jika di dalam Row yang mengisi lebar
            .height(64.dp)
    ) {
        Text(text = text ?: "", fontSize = 18.sp) // Tampilkan teks jika ikon tidak ada

    }
}

@Composable
fun CalculatorApp() {
    var expression by remember { mutableStateOf("0") }
    var history by remember { mutableStateOf(listOf<String>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = 16.dp,
                top = 32.dp,
                end = 16.dp,
                bottom = 16.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            reverseLayout = true
        ) {
            items(history) { historyEntry ->
                Text(
                    text = historyEntry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    textAlign = TextAlign.End
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = expression,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
            fontSize = 48.sp,
            textAlign = TextAlign.End
        )


        val buttonRows = listOf(
            listOf("7", "8", "9", "⌫"),
            listOf("4", "5", "6", "/"),
            listOf("1", "2", "3", "*"),
            listOf("0", "C", "=", "-"),
            listOf("(", ")", "^", "+")
        )

        buttonRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { buttonText ->
                    CalculatorButton(
                        text = buttonText,
                        onClick = {
                            if (buttonText == "=") {
                                val result = Hitung(expression)
                                val newHistoryEntry = "$expression=$result"
                                history = history + newHistoryEntry
                                expression = result.toString()
                            } else if (buttonText == "⌫"){
                                expression = expression.dropLast(1)
                                if (expression.isEmpty()) {
                                    expression = "0"
                                }
                            }
                            else if (expression == "0" && buttonText in "0123456789") {
                                expression = buttonText
                            } else if(buttonText == "C"){
                                expression = "0"
                                history = listOf()
                            } else {
                                expression += buttonText
                            }
                        }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorAppPreview() {
    KalkulatorAppTheme {
        CalculatorApp()
    }
}

