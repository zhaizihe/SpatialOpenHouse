package com.tju.spatial.openhouse.data

/** 一个房间：在户型平面中的左上角 (x, z) 与宽 w、进深 d，单位米。 */
data class Room(
    val id: String,
    val name: String,
    val x: Float,
    val z: Float,
    val w: Float,
    val d: Float,
) {
    val area: Float get() = w * d
}

/** 墙上的门洞：start / end 为沿墙方向的绝对坐标（米）。 */
data class Opening(
    val start: Float,
    val end: Float,
)

/** 一段墙：从 (x1, z1) 到 (x2, z2)，只能水平或垂直。 */
data class WallSegment(
    val x1: Float,
    val z1: Float,
    val x2: Float,
    val z2: Float,
    val openings: List<Opening> = emptyList(),
)

data class FloorPlan(
    val name: String,
    val subtitle: String,
    val width: Float,
    val depth: Float,
    val rooms: List<Room>,
    val walls: List<WallSegment>,
) {
    fun room(id: String): Room? = rooms.firstOrNull { it.id == id }
}

/**
 * 示例户型：一室一厅，外轮廓 7.8m × 5.4m（约 42㎡），层高 2.6m。
 *
 *  +------ 客厅 4.2×3.6 ------+---- 主卧 3.6×3.6 ----+
 *  |                          |                      |
 *  +------+----------+--------+                      |
 *  | 厨房 | 卫生间   |        阳台 3.6×1.8           |
 *  +------+----------+--------+----------------------+
 */
val ONE_BEDROOM_PLAN = FloorPlan(
    name = "一室一厅 · 约 42㎡",
    subtitle = "7.8m × 5.4m · 层高 2.6m",
    width = 7.8f,
    depth = 5.4f,
    rooms = listOf(
        Room("living", "客厅", 0f, 0f, 4.2f, 3.6f),
        Room("bedroom", "主卧", 4.2f, 0f, 3.6f, 3.6f),
        Room("kitchen", "厨房", 0f, 3.6f, 2.2f, 1.8f),
        Room("bath", "卫生间", 2.2f, 3.6f, 2.0f, 1.8f),
        Room("balcony", "阳台", 4.2f, 3.6f, 3.6f, 1.8f),
    ),
    walls = listOf(
        // 外墙
        WallSegment(0f, 0f, 7.8f, 0f),
        WallSegment(0f, 0f, 0f, 5.4f, listOf(Opening(1.2f, 2.1f))), // 入户门
        WallSegment(7.8f, 0f, 7.8f, 5.4f),
        WallSegment(0f, 5.4f, 7.8f, 5.4f),
        // 客厅 / 主卧 隔墙 + 卧室门
        WallSegment(4.2f, 0f, 4.2f, 3.6f, listOf(Opening(1.4f, 2.3f))),
        // 客厅 / 厨房、卫生间 隔墙 + 两个门洞
        WallSegment(0f, 3.6f, 4.2f, 3.6f, listOf(Opening(0.8f, 1.7f), Opening(2.8f, 3.7f))),
        // 厨房 / 卫生间 隔墙
        WallSegment(2.2f, 3.6f, 2.2f, 5.4f),
        // 主卧 / 阳台 隔墙 + 门洞
        WallSegment(4.2f, 3.6f, 7.8f, 3.6f, listOf(Opening(5.2f, 6.4f))),
        // 卫生间 / 阳台 隔墙
        WallSegment(4.2f, 3.6f, 4.2f, 5.4f),
    ),
)
