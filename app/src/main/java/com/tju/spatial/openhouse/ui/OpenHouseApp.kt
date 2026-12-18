package com.tju.spatial.openhouse.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import com.pico.spatial.ui.platform.containers.StageStyle
import com.pico.spatial.ui.platform.containers.closeStage
import com.tju.spatial.openhouse.STAGE_SHOWROOM_ID
import com.tju.spatial.openhouse.state.ShowroomState
import kotlinx.coroutines.launch
import java.util.Locale

private val BG = Color(0xFF11151E)
private val CARD = Color(0xFF1B2230)
private val CARD_SOFT = Color(0xFF232C3D)
private val CHIP = Color(0xFF2A3448)
private val ACCENT = Color(0xFFF6A85C)
private val TEXT_MAIN = Color(0xFFF4F6FA)
private val TEXT_SUB = Color(0xFF9AA5B8)
private val ROOM_NORMAL = Color(0xFFE4E8F0)
private val ROOM_SELECTED = Color(0xFFF6A85C)
private val ROOM_TEXT = Color(0xFF1A2030)

/** 平面图缩放：1 米 = 44 dp */
private const val SCALE = 44f

private val CHIP_QUESTIONS = listOf(
    "客厅放得下 1.8 米床吗？",
    "主卧放得下 1.8 米床吗？",
    "主卧放得下 2 米衣柜吗？",
    "厨房放得下 0.8 米冰箱吗？",
    "卫生间放得下 0.6 米洗衣机吗？",
    "阳台放得下 2.2 米沙发吗？",
)

@Composable
fun OpenHouseApp(modifier: Modifier = Modifier) {
    val navigator = LocalSpatialNavigator.current
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BG, RoundedCornerShape(24.dp))
            .padding(28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // 左：户型平面图 + 进入样板间
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Text("空间看房", fontSize = 30.sp, fontWeight = FontWeight(700), color = TEXT_MAIN)
                Spacer(Modifier.height(4.dp))
                Text(
                    "1:1 空间样板间 · ${ShowroomState.plan.name} · ${ShowroomState.plan.subtitle}",
                    fontSize = 14.sp,
                    color = TEXT_SUB,
                )
                Spacer(Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(CARD, RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Text(
                        "户型平面图（点房间切换高亮）",
                        fontSize = 16.sp,
                        fontWeight = FontWeight(500),
                        color = TEXT_MAIN,
                    )
                    Spacer(Modifier.height(14.dp))
                    FloorplanView()
                    Spacer(Modifier.height(12.dp))
                    val room = ShowroomState.selectedRoom
                    Text(
                        "已选：${room.name} · ${fmt(room.w)}m × ${fmt(room.d)}m · ${fmt(room.area)}㎡",
                        fontSize = 13.sp,
                        color = TEXT_SUB,
                    )
                }

                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PillButton("进入 1:1 空间样板间", ACCENT, Color(0xFF1A1206)) {
                        scope.launch {
                            navigator.openStage(id = STAGE_SHOWROOM_ID, style = StageStyle.Full)
                        }
                    }
                    PillButton("退出样板间", CARD_SOFT, TEXT_MAIN) {
                        scope.launch { closeStage() }
                    }
                }
            }

            // 右：尺寸问答
            Column(
                modifier = Modifier
                    .width(430.dp)
                    .fillMaxHeight()
                    .background(CARD, RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Text("尺寸 AI 问答", fontSize = 18.sp, fontWeight = FontWeight(500), color = TEXT_MAIN)
                Spacer(Modifier.height(4.dp))
                Text("不会读户型图？直接问放不放得下。", fontSize = 13.sp, color = TEXT_SUB)
                Spacer(Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(CARD_SOFT, RoundedCornerShape(14.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        "你问：${ShowroomState.question}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight(500),
                        color = TEXT_MAIN,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        ShowroomState.answer,
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        color = TEXT_MAIN,
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text("点一个问题试试：", fontSize = 13.sp, color = TEXT_SUB)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CHIP_QUESTIONS.forEach { q ->
                        Chip(q) { ShowroomState.ask(q) }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloorplanView() {
    val plan = ShowroomState.plan
    Box(modifier = Modifier.size((plan.width * SCALE).dp, (plan.depth * SCALE).dp)) {
        plan.rooms.forEach { room ->
            val selected = room.id == ShowroomState.selectedRoomId
            Box(
                modifier = Modifier
                    .offset((room.x * SCALE).dp, (room.z * SCALE).dp)
                    .size((room.w * SCALE).dp, (room.d * SCALE).dp)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) ROOM_SELECTED else ROOM_NORMAL)
                    .clickable { ShowroomState.select(room.id) },
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(room.name, fontSize = 14.sp, fontWeight = FontWeight(500), color = ROOM_TEXT)
                    Text(
                        "${fmt(room.area)}㎡",
                        fontSize = 11.sp,
                        color = ROOM_TEXT.copy(alpha = 0.72f),
                    )
                }
            }
        }
    }
}

@Composable
private fun PillButton(
    label: String,
    background: Color,
    foreground: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight(500), color = foreground)
    }
}

@Composable
private fun Chip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CHIP)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, fontSize = 13.sp, color = TEXT_MAIN)
    }
}

private fun fmt(value: Float): String = String.format(Locale.US, "%.1f", value)
