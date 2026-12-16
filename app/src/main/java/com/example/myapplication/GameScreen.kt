package com.example.myapplication

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.core.math.MathUtils

//여러곳에 필요한 값들은 상수로 선언
const val BOARD_WIDTH = 320f
const val BOARD_HEIGHT = 480f
const val PLAYER_RADIUS = 8f

@Composable
fun GameScreen() {
    var playerX by remember { mutableFloatStateOf(BOARD_WIDTH / 2) } //플레이어 위치 기억
    var playerY by remember { mutableFloatStateOf(BOARD_HEIGHT / 2) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameBoard(playerX, playerY, onDrag = { moveX, moveY ->
            playerX = MathUtils.clamp(playerX + moveX, PLAYER_RADIUS, BOARD_WIDTH - PLAYER_RADIUS)
            playerY = MathUtils.clamp(playerY + moveY, PLAYER_RADIUS, BOARD_HEIGHT - PLAYER_RADIUS)
        })
    }
}

@Composable
fun GameBoard(playerX: Float, playerY: Float, onDrag: (Float, Float) -> Unit) {
    Canvas( //게임판 만들기
        modifier = Modifier
            .size(BOARD_WIDTH.dp, BOARD_HEIGHT.dp)
            .background(Color.Black)
            .pointerInput(Unit) { //손가락 감지
                detectDragGestures { change, dragAmount -> //드래그하는 동안 실행됨
                    change.consume()
                    onDrag(dragAmount.x.toDp().value, dragAmount.y.toDp().value)
                }
            }
    ) {
        drawCircle(
            color = Color.Cyan,
            radius = PLAYER_RADIUS.dp.toPx(),
            center = Offset(playerX.dp.toPx(), playerY.dp.toPx())
        )
    }
}
