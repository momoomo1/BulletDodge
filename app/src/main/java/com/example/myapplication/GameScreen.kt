package com.example.myapplication

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    val side = Random.nextInt(4)//총알이 튀어나올 위치 정하기
    if (side == 0) y = BULLET_RADIUS
    if (side == 1) y = BOARD_HEIGHT - BULLET_RADIUS
    if (side == 2) x = BULLET_RADIUS
    if (side == 3) x = BOARD_WIDTH - BULLET_RADIUS

    val cx = (playerX - x) / 100 //총알이 한 번 움직일때 거리 (플레이어의 위치 - 총알의 위치) / 100
    val cy = (playerY - y) / 100
    return Bullet(x, y, cx, cy)
}

fun isHit(playerX: Float, playerY: Float, x: Float, y: Float): Boolean { //총알 맞음 유무 체크
    val dx = playerX - x //가로 거리
    val dy = playerY - y // 세로 거리
    val distance = PLAYER_RADIUS + BULLET_RADIUS //총알과 플레이어 기준 거리
    return dx * dx + dy * dy < distance * distance //기준 거리보다 작으면 피격판정
}

@Composable
fun GameScreen(isStopped: Boolean) {
    var playerX by remember { mutableFloatStateOf(BOARD_WIDTH / 2) } //플레이어 위치 기억
    var playerY by remember { mutableFloatStateOf(BOARD_HEIGHT / 2) }
    var bullets by remember { mutableStateOf(listOf<Bullet>()) } //총알 기억
    var time by remember { mutableIntStateOf(0) } //코루틴안에서는 멈추면 0으로 초기화 됐었음
    var isRunning by remember { mutableStateOf(false) } //게임 실행 유무
    var isGameOver by remember { mutableStateOf(false) } // 총알 피격 유무

    LaunchedEffect(isStopped) {
        if (isStopped) isRunning = false
    }

    //코루틴1.
    LaunchedEffect(isRunning) { //isRuning으로 시작 종료 할 수 있게
        if (isRunning) {
            Log.d("BulletDodge", "게임 루프 시작 time=$time")
            while (isRunning) {
                delay(16)
                time = time + 1
                val interval = MathUtils.clamp(20 - time / 200, 6, 20) //시간이 지날수록 생성 주기 짧아지게 6보자 작아지면 6으로 20보다 커지면 20으로
                if (time % 60 == 0) Log.d("BulletDodge", "게임 루프 실행 중 time=$time 간격=$interval 총알 개수=${bullets.size}")

                val newBullets = mutableListOf<Bullet>() //list 생성
                for (bullet in bullets) { //bullets에서 총알 가져오기
                    val x = bullet.x + bullet.cx //위치 계산
                    val y = bullet.y + bullet.cy
                    if (x >= BULLET_RADIUS && x <= BOARD_WIDTH - BULLET_RADIUS && y >= BULLET_RADIUS && y <= BOARD_HEIGHT - BULLET_RADIUS) { //위치 저장
                        newBullets.add(Bullet(x, y, bullet.cx, bullet.cy))
                    }
                    if (isHit(playerX, playerY, x, y)) { //피격시 정지
                        isGameOver = true
                        isRunning = false
                    }
                }
                if (time % interval == 0) {
                    newBullets.add(newBullet(playerX, playerY))
                }
                bullets = newBullets //새로쓰기
            }
        } else { //멈췄을 때
            Log.d("BulletDodge", "게임 루프 멈춤 time=$time gameOver=$isGameOver")
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isGameOver) {
            Text("게임 오버! 점수: ${time / 60}", fontSize = 24.sp)
        } else {
            Text("점수: ${time / 60}", fontSize = 24.sp)
        }

        GameBoard(playerX, playerY, bullets, onDrag = { moveX, moveY ->
            if (isRunning) {//게임 진행중일때만 움직임
                playerX = MathUtils.clamp(playerX + moveX, PLAYER_RADIUS, BOARD_WIDTH - PLAYER_RADIUS)
                playerY = MathUtils.clamp(playerY + moveY, PLAYER_RADIUS, BOARD_HEIGHT - PLAYER_RADIUS)
            }
        })

        Button(onClick = {
            if (isGameOver) {//다시시작
                playerX = BOARD_WIDTH / 2
                playerY = BOARD_HEIGHT / 2
                bullets = listOf()
                time = 0
                isGameOver = false
            }
            isRunning = !isRunning
        }) {
            if (isRunning) { //실행중일 때는 일시정지
                Text("일시정지")
            } else if (isGameOver) {
                Text("다시 시작")
            } else if (time > 0) { //게임이 한 번이라도 진행된 상태이고 게임오버가 아니면
                Text("계속")
            } else { //처음 화면
                Text("시작")
            }
        }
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
        //player 그리기
        drawCircle(
            color = Color.Cyan,
            radius = PLAYER_RADIUS.dp.toPx(),
            center = Offset(playerX.dp.toPx(), playerY.dp.toPx())
        )
        //총알 그리기
        for (bullet in bullets) {
            drawCircle(
                color = Color.Red,
                radius = BULLET_RADIUS.dp.toPx(),
                center = Offset(bullet.x.dp.toPx(), bullet.y.dp.toPx())
            )
        }
    }
}
