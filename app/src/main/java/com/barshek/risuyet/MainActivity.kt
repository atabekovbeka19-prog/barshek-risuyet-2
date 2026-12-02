
package com.barshek.risuyet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Stroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DrawingApp()
        }
    }
}

@Composable
fun DrawingApp() {
    val strokes = remember { mutableStateListOf<Stroke>() }
    var currentPoints by remember { mutableStateOf(listOf<Offset>()) }
    var selectedColor by remember { mutableStateOf(Color.Black) }
    var brushSize by remember { mutableFloatStateOf(8f) }

    val colors = listOf(
        Color.Black, Color.Red, Color.Blue, Color.Green,
        Color.Yellow, Color.Magenta, Color.Cyan,
        Color(0xFFFF9800), Color(0xFF795548), Color.White
    )

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFFF8E7))
                .padding(12.dp)
        ) {
            Text(
                "🐑 Барашек рисует",
                fontSize = 26.sp,
                color = Color(0xFF795548)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                colors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(color, CircleShape)
                            .pointerInput(color) {
                                detectDragGestures(
                                    onDragStart = { selectedColor = color }
                                ) { _, _ -> }
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Размер кисти: ${brushSize.toInt()}")

            Slider(
                value = brushSize,
                onValueChange = { brushSize = it },
                valueRange = 2f..30f
            )

            Row {
                Button(onClick = {
                    if (strokes.isNotEmpty()) {
                        strokes.removeAt(strokes.lastIndex)
                    }
                }) {
                    Text("Отменить")
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(onClick = {
                    strokes.clear()
                    currentPoints = emptyList()
                }) {
                    Text("Очистить")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White)
                    .pointerInput(selectedColor, brushSize) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPoints = listOf(offset)
                            },
                            onDrag = { change, _ ->
                                currentPoints =
                                    currentPoints + change.position
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    strokes.add(
                                        Stroke(
                                            currentPoints,
                                            selectedColor,
                                            brushSize
                                        )
                                    )
                                }
                                currentPoints = emptyList()
                            }
                        )
                    }
            ) {
                val allStrokes = strokes.toList() +
                    if (currentPoints.isNotEmpty()) {
                        listOf(Stroke(currentPoints, selectedColor, brushSize))
                    } else {
                        emptyList()
                    }

                allStrokes.forEach { stroke ->
                    stroke.points.zipWithNext().forEach { (start, end) ->
                        drawLine(
                            color = stroke.color,
                            start = start,
                            end = end,
                            strokeWidth = stroke.width,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}
