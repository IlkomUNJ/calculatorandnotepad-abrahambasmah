package com.example.cobacoba

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cobacoba.ui.theme.CobacobaTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import kotlin.math.*


import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CobacobaTheme {
                MyApp(modifier = Modifier.fillMaxSize())
            }
        }
    }
}


enum class AppScreen(val title: String) {
    CALCULATOR("Calculator"),
    TEXT_EDITOR("Text Editor")
}


internal class ExpressionEvaluator(private val expression: String) {
    private var pos = -1
    private var ch = 0

    private fun nextChar() {
        ch = if (++pos < expression.length) expression[pos].code else -1
    }

    private fun eat(charToEat: Int): Boolean {
        while (ch == ' '.code) nextChar()
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    fun evaluate(): Double {
        nextChar()
        val x = parseExpression()
        if (pos < expression.length) throw RuntimeException("Unexpected character at end: " + ch.toChar())
        return x
    }

    private fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            if (eat('+'.code)) x += parseTerm()
            else if (eat('-'.code)) x -= parseTerm()
            else return x
        }
    }

    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            if (eat('X'.code) || eat('*'.code)) x *= parseFactor()
            else if (eat('/'.code)) x /= parseFactor()
            else return x
        }
    }

    private fun parseFactor(): Double {
        if (eat('+'.code)) return parseFactor()
        if (eat('-'.code)) return -parseFactor()

        var x: Double
        val startPos = pos

        if (eat('('.code)) {
            x = parseExpression()
            eat(')'.code)
        }
        else if (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) {
            while (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) nextChar()
            x = expression.substring(startPos, pos).toDouble()
        }
        else {
            if (ch != -1) throw RuntimeException("Unexpected character: " + ch.toChar())
            else throw RuntimeException("Empty expression")
        }

        if (eat('^'.code)) x = x.pow(parseFactor())

        return x
    }
}


@Composable
fun MyApp(modifier: Modifier = Modifier) {
    var shouldShowOnboarding by rememberSaveable { mutableStateOf(true) }

    Surface(modifier) {
        if (shouldShowOnboarding) {
            OnboardingScreen(onContinueClicked = { shouldShowOnboarding = false })
        } else {

            SuperAppMainScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAppMainScreen(modifier: Modifier = Modifier) {
    var currentScreen by rememberSaveable { mutableStateOf(AppScreen.CALCULATOR) }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            AppBottomNavigation(
                currentScreen = currentScreen,
                onScreenSelected = { currentScreen = it }
            )
        }
    ) { innerPadding ->

        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {

                AppScreen.CALCULATOR -> Greetings(modifier = Modifier.fillMaxSize())

                AppScreen.TEXT_EDITOR -> TextEditorScreen(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
fun AppBottomNavigation(
    currentScreen: AppScreen,
    onScreenSelected: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val screens = AppScreen.values()

    NavigationBar(modifier = modifier) {
        screens.forEach { screen ->
            val icon = when (screen) {

                AppScreen.CALCULATOR -> Icons.Filled.Add
                AppScreen.TEXT_EDITOR -> Icons.Filled.Edit
            }
            NavigationBarItem(
                icon = { Icon(icon, contentDescription = screen.title) },
                label = { Text(screen.title) },
                selected = (currentScreen == screen),
                onClick = { onScreenSelected(screen) }
            )
        }
    }
}


@Composable
fun OnboardingScreen(
    onContinueClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Welcome to the Super App!")
        ElevatedButton(
            modifier = Modifier.padding(vertical = 24.dp),
            onClick = onContinueClicked
        ) {
            Text("Continue")
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextEditorScreen(modifier: Modifier = Modifier) {

    var text by rememberSaveable { mutableStateOf("Start typing here...") }


    var fontSizeValue by rememberSaveable { mutableStateOf(16f) }
    var isBold by rememberSaveable { mutableStateOf(false) }
    var isItalic by rememberSaveable { mutableStateOf(false) }


    val currentTextStyle = TextStyle(
        fontSize = fontSizeValue.sp,
        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (isItalic) FontStyle.Italic else FontStyle.Normal
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Simple Text Editor",
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )


        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {

            ElevatedButton(onClick = { isBold = !isBold }) {
                Text("Bold", fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
            }


            ElevatedButton(onClick = { isItalic = !isItalic }) {
                Text("Italic", fontStyle = if (isItalic) FontStyle.Italic else FontStyle.Normal)
            }


            ElevatedButton(onClick = {
                isBold = false
                isItalic = false
            }) {
                Text("Normal")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {

            ElevatedButton(onClick = { fontSizeValue -= 2 }, enabled = fontSizeValue > 10f) {
                Text("A-")
            }
            Text("${fontSizeValue.toInt()} sp", modifier = Modifier.padding(horizontal = 8.dp))
            ElevatedButton(onClick = { fontSizeValue += 2 }, enabled = fontSizeValue < 40f) {
                Text("A+")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            label = { Text("Your document") },

            textStyle = currentTextStyle
        )
    }
}




@Composable
private fun Greetings(
    modifier: Modifier = Modifier
) {
    var isScientific by rememberSaveable { mutableStateOf(false) }
    var displayExpression by rememberSaveable { mutableStateOf("") }
    var currentResult by rememberSaveable { mutableStateOf("0") }

    var isResultCalculated by rememberSaveable { mutableStateOf(false) }


    fun calculateResult(): String {
        if (displayExpression.isEmpty()) return "0"

        return try {
            val expressionString = displayExpression.replace("%", "/100")
            val result = ExpressionEvaluator(expressionString).evaluate()

            val tolerance = 1E-10

            if (abs(result) < tolerance) {
                "0"
            } else if (result.isFinite() && result % 1.0 == 0.0) {
                result.toLong().toString()
            } else if (result.isFinite()) {
                String.format("%.6f", result).toDouble().toString()
            } else {
                "Error"
            }
        } catch (e: Exception) {
            "Error"
        }
    }


    fun applyScientificFunction(func: String) {

        if (displayExpression.isNotEmpty() && !isResultCalculated) {
            currentResult = calculateResult()
        }

        val currentValue = currentResult.toDoubleOrNull()
        if (currentValue == null || currentResult == "Error") return

        val result = try {
            when (func) {
                "sin" -> sin(Math.toRadians(currentValue))
                "cos" -> cos(Math.toRadians(currentValue))
                "tan" -> tan(Math.toRadians(currentValue))
                "sqrt" -> sqrt(currentValue)
                "log" -> log10(currentValue)
                "ln" -> ln(currentValue)
                "x!" -> {
                    (1..currentValue.toInt()).reduce { acc, i -> acc * i }.toDouble()
                }
                "1x" -> 1.0 / currentValue
                "arcsin" -> Math.toDegrees(asin(currentValue))
                "arccos" -> Math.toDegrees(acos(currentValue))
                "arctan" -> Math.toDegrees(atan(currentValue))
                else -> return
            }
        } catch (e: Exception) {
            currentResult = "Error"
            return
        }


        currentResult = calculateResult().let { resultString ->
            val tolerance = 1E-10
            if (abs(result) < tolerance) "0"
            else if (result.isFinite() && result % 1.0 == 0.0) result.toLong().toString()
            else if (result.isFinite()) String.format("%.6f", result).toDouble().toString()
            else "Error"
        }


        displayExpression = currentResult
        isResultCalculated = true
    }


    fun onButtonClick(button: String) {
        when (button) {
            "AC" -> {
                displayExpression = ""
                currentResult = "0"
                isResultCalculated = false
            }
            "Del" -> {
                if (displayExpression.isNotEmpty() && displayExpression != currentResult) {
                    displayExpression = displayExpression.dropLast(1)
                }

                if (displayExpression.isEmpty() || displayExpression == "-") {
                    currentResult = "0"
                    isResultCalculated = false
                } else {
                    currentResult = calculateResult()
                    isResultCalculated = false
                }
            }
            "=" -> {
                currentResult = calculateResult()
                displayExpression = currentResult
                isResultCalculated = true // Mark as finalized calculation
            }
            "+/-" -> {
                val currentValue = currentResult.toDoubleOrNull() ?: 0.0
                currentResult = (-currentValue).toString()
                displayExpression = currentResult
                isResultCalculated = true
            }

            in listOf("sin", "cos", "tan", "sqrt", "log", "ln", "1x", "x!", "arcsin", "arccos", "arctan") -> {
                applyScientificFunction(button)
            }

            "x^y" -> {

                displayExpression = currentResult + "^"
                isResultCalculated = false
            }

            else -> {
                val isOperator = listOf("+", "-", "X", "/", "^", "%").contains(button)

                if (isResultCalculated) {

                    if (isOperator) {

                        displayExpression = currentResult + button
                    } else {

                        displayExpression = button
                    }
                    isResultCalculated = false
                    currentResult = calculateResult()
                } else {

                    displayExpression += button
                    currentResult = calculateResult()
                }
            }
        }
    }



    Row (modifier = modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Max)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 10.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                displayExpression,
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .padding(vertical = 10.dp, horizontal = 10.dp),
                textAlign = TextAlign.Right,
                fontSize = 20.sp,
            )
            Text(
                currentResult,
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .padding(vertical = 10.dp, horizontal = 10.dp),
                textAlign = TextAlign.Right,
                fontSize = 40.sp,
            )


            Row(modifier = Modifier.weight(0.8f).fillMaxWidth().fillMaxHeight()) {
                ElevatedButton(
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 5.dp, vertical = 5.dp),
                    onClick = { isScientific = !isScientific }
                ) {
                    Text(if (isScientific) "BASIC" else "SCIENTIFIC")
                }
            }


            if (isScientific) {
                ScientificRow(
                    buttonTexts = listOf("sin", "cos", "tan", "sqrt"),
                    onButtonClick = ::onButtonClick,
                    modifier = Modifier.weight(0.8f).fillMaxWidth().fillMaxHeight()
                )

                ScientificRow(
                    buttonTexts = listOf("arcsin", "arccos", "arctan", "log"),
                    onButtonClick = ::onButtonClick,
                    modifier = Modifier.weight(0.8f).fillMaxWidth().fillMaxHeight()
                )

                ScientificRow(
                    buttonTexts = listOf("1x", "x!", "x^y", "ln"),
                    onButtonClick = ::onButtonClick,
                    modifier = Modifier.weight(0.8f).fillMaxWidth().fillMaxHeight()
                )
            }



            ButtonRow(
                buttonTexts = listOf("AC", "Del", "%", "/"),
                onButtonClick = ::onButtonClick,
                modifier = Modifier.weight(0.8f).fillMaxWidth().fillMaxHeight()
            )


            ButtonRow(
                buttonTexts = listOf("1", "2", "3", "X"),
                onButtonClick = ::onButtonClick,
                modifier = Modifier.weight(0.8f).fillMaxWidth().fillMaxHeight()
            )


            ButtonRow(
                buttonTexts = listOf("4", "5", "6", "+"),
                onButtonClick = ::onButtonClick,
                modifier = Modifier.weight(0.8f).fillMaxWidth().fillMaxHeight()
            )


            ButtonRow(
                buttonTexts = listOf("7", "8", "9", "-"),
                onButtonClick = ::onButtonClick,
                modifier = Modifier.weight(0.8f).fillMaxWidth().fillMaxHeight()
            )


            Row(modifier = Modifier.weight(0.8f).fillMaxWidth().fillMaxHeight()) {
                val bottomRowButtons = listOf("+/-", "0", ".")
                bottomRowButtons.forEach { text ->
                    ElevatedButton(
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(horizontal = 5.dp, vertical = 5.dp),
                        onClick = { onButtonClick(text) }
                    ) {
                        Text(text)
                    }
                }

                ElevatedButton(
                    shape = CircleShape,
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = Color.Gray,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 5.dp, vertical = 5.dp),
                    onClick = { onButtonClick("=") }
                ) {
                    Text("=")
                }
            }
        }
    }
}



@Composable
private fun ButtonRow(
    buttonTexts: List<String>,
    onButtonClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        buttonTexts.forEach { text ->
            ElevatedButton(
                shape = CircleShape,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 5.dp, vertical = 5.dp),
                onClick = { onButtonClick(text) }
            ) {
                Text(text)
            }
        }
    }
}

@Composable
private fun ScientificRow(
    buttonTexts: List<String>,
    onButtonClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        buttonTexts.forEach { text ->
            ElevatedButton(
                shape = CircleShape,
                colors = ButtonDefaults.elevatedButtonColors(
                    containerColor = Color(0xFFADD8E6),
                    contentColor = Color.Black
                ),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 2.dp, vertical = 5.dp),
                onClick = { onButtonClick(text) }
            ) {
                Text(text, fontSize = 12.sp)
            }
        }
    }
}



@Preview(showBackground = true, widthDp = 320, heightDp = 320)
@Composable
fun OnboardingPreview() {
    CobacobaTheme {
        OnboardingScreen(onContinueClicked = {})
    }
}


@Preview(showBackground = true, widthDp = 320)
@Composable
fun GreetingPreview() {
    CobacobaTheme {
        Greetings()
    }
}

@Preview
@Composable
fun MyAppPreview() {
    CobacobaTheme {
        MyApp(Modifier.fillMaxSize())
    }
}


@Preview(showBackground = true, widthDp = 320)
@Composable
fun TextEditorPreview() {
    CobacobaTheme {
        TextEditorScreen()
    }
}


@Preview(showBackground = true)
@Composable
fun SuperAppMainPreview() {
    CobacobaTheme {
        SuperAppMainScreen()
    }
}