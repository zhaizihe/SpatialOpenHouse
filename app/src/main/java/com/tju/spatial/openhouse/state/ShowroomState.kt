package com.tju.spatial.openhouse.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.math.Color4
import com.tju.spatial.openhouse.data.ONE_BEDROOM_PLAN
import com.tju.spatial.openhouse.data.QaEngine
import com.tju.spatial.openhouse.data.Room

/**
 * 2D 窗口与 3D 样板间之间共享的状态（同一进程内，用 Compose state 驱动重组）。
 */
object ShowroomState {
    val plan = ONE_BEDROOM_PLAN

    var selectedRoomId by mutableStateOf(plan.rooms.first().id)
        private set

    var question by mutableStateOf("客厅放得下 1.8 米床吗？")
        private set

    var answer by mutableStateOf("点下面的问题，看看这个房间放不放得下。")
        private set

    private var floorMaterials: Map<String, PhysicallyBasedMaterial> = emptyMap()

    val selectedRoom: Room
        get() = plan.room(selectedRoomId) ?: plan.rooms.first()

    /** 选中房间：平面图高亮 + 3D 中对应房间地面变色。 */
    fun select(roomId: String) {
        if (plan.room(roomId) == null || roomId == selectedRoomId) return
        selectedRoomId = roomId
        applyHighlight()
    }

    /** 提问：规则回答，并把高亮切到问题里提到的房间。 */
    fun ask(text: String) {
        val result = QaEngine.answer(text, selectedRoom, plan)
        question = text
        answer = result.text
        selectedRoomId = result.roomId
        applyHighlight()
    }

    /** 3D 场景构建完成后，把各地面材质交给状态层管理。 */
    fun attachFloors(materials: Map<String, PhysicallyBasedMaterial>) {
        floorMaterials = materials
        applyHighlight()
    }

    fun applyHighlight() {
        floorMaterials.forEach { (id, material) ->
            if (material.valid) {
                material.setBaseColor(if (id == selectedRoomId) SELECTED_FLOOR else NORMAL_FLOOR)
            }
        }
    }

    val NORMAL_FLOOR = Color4(0.86f, 0.88f, 0.92f, 1f)
    val SELECTED_FLOOR = Color4(1.0f, 0.66f, 0.26f, 1f)
}
