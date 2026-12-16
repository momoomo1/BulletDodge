package com.example.myapplication

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.core.math.MathUtils
import kotlin.random.Random
import kotlinx.coroutines.delay

//여러곳에 필요한 값들은 상수로 선언
const val BOARD_WIDTH = 320f //판 크기
const val BOARD_HEIGHT = 480f
const val PLAYER_RADIUS = 8f //플레이어 크기
const val BULLET_RADIUS = 5f //총알 크기

// 총알생성
fun newBullet(playerX: Float, playerY: Float): Bullet {
    var x = Random.nextFloat() * BOARD_WIDTH //0부터 width사이
    var y = Random.nextFloat() * BOARD_HEIGHT // 위와 동일

    val side = Random.nextInt(4)//벽 위치
    if (side == 0) y = 0f
    if (side == 1) y = BOARD_HEIGHT
    if (side == 2) x = 0f
    if (side == 3) x = BOARD_WIDTH

    val cx = (playerX - x) / 100 //총알이 한 번 움직일때 거리
    val cy = (playerY - y) / 100
    return Bullet(x, y, cx, cy)
}

@Composable
fun GameScreen() {
    var playerX by remember { mutableFloatStateOf(BOARD_WIDTH / 2) } //플레이어 위치 기억
    var playerY by remember { mutableFloatStateOf(BOARD_HEIGHT / 2) }
    var bullets by remember { mutableStateOf(listOf<Bullet>()) } //총알 기억
    //코루틴1.
    LaunchedEffect(Unit) {
        var time = 0
        while (true) { //무한 반복
            delay(16)
            time = time + 1
            if (time % 60 == 0) Log.d("BulletDodge", "총알 개수=${bullets.size}")

            val newBullets = mutableListOf<Bullet>() //list 생성
            for (bullet in bullets) { //bullets에서 총알 가져오기
                val x = bullet.x + bullet.cx //위치 계산
                val y = bullet.y + bullet.cy
                if (x >= 0f && x <= BOARD_WIDTH && y >= 0f && y <= BOARD_HEIGHT) { //위치 저장
                    newBullets.add(Bullet(x, y, bullet.cx, bullet.cy))
                }
            }
            if (time % 20 == 0) { //20번 마다 새 총알 만들기
                newBullets.add(newBullet(playerX, playerY))
            }
            bullets = newBullets //새로쓰기
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameBoard(playerX, playerY, bullets, onDrag = { moveX, moveY ->
            playerX = MathUtils.clamp(playerX + moveX, PLAYER_RADIUS, BOARD_WIDTH - PLAYER_RADIUS)
            playerY = MathUtils.clamp(playerY + moveY, PLAYER_RADIUS, BOARD_HEIGHT - PLAYER_RADIUS)
        })
    }
}

@Composable
fun GameBoard(playerX: Float, playerY: Float, bullets: List<Bullet>, onDrag: (Float, Float) -> Unit) {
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

        for (bullet in bullets) {
            drawCircle(
                color = Color.Red,
                radius = BULLET_RADIUS.dp.toPx(),
                center = Offset(bullet.x.dp.toPx(), bullet.y.dp.toPx())
            )
        }
    }
}
