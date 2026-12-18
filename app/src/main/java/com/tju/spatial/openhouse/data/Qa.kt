package com.tju.spatial.openhouse.data

import java.util.Locale

data class QaResult(val roomId: String, val text: String)

/**
 * 本地规则式"尺寸问答"：不依赖网络和 API Key，保证现场演示一定答得出来。
 * 支持"客厅放得下 1.8 米床吗""主卧多大"这类问法。
 */
object QaEngine {
    private data class Fixture(
        val keyword: String,
        val label: String,
        val width: Float,
        val depth: Float,
    )

    private val FIXTURES = listOf(
        Fixture("床", "床", 1.5f, 2.0f),
        Fixture("衣柜", "衣柜", 2.0f, 0.6f),
        Fixture("书桌", "书桌", 1.2f, 0.6f),
        Fixture("沙发", "沙发", 2.2f, 0.9f),
        Fixture("餐桌", "餐桌", 1.4f, 0.8f),
        Fixture("冰箱", "冰箱", 0.8f, 0.7f),
        Fixture("洗衣机", "洗衣机", 0.6f, 0.6f),
    )

    private val NUMBER = Regex("""(\d+(?:\.\d+)?)\s*(?:米|m|M)?""")

    /** 两侧合计预留的走动余量（米） */
    private const val CLEARANCE = 0.6f

    fun answer(rawQuestion: String, fallback: Room, plan: FloorPlan): QaResult {
        val question = rawQuestion.trim()
        val room = plan.rooms.firstOrNull { question.contains(it.name) }
            ?: aliasRoom(question, plan)
            ?: fallback

        if (question.contains("多大") || question.contains("面积") ||
            question.contains("几平") || question.contains("尺寸")
        ) {
            return QaResult(
                room.id,
                "${room.name} ${fmt(room.w)}m × ${fmt(room.d)}m，面积约 ${fmt(room.area)}㎡，层高 2.6m。",
            )
        }

        val fixture = FIXTURES.firstOrNull { question.contains(it.keyword) }
            ?: return QaResult(
                room.id,
                "这个问题我还没学会。试试点下面的问题：客厅放得下 1.8 米床吗？",
            )

        val size = NUMBER.find(question)?.groupValues?.getOrNull(1)?.toFloatOrNull()
        val fw: Float
        val fd: Float
        val note: String
        if (size != null) {
            fw = size
            fd = if (fixture.keyword == "床") 2.0f else fixture.depth
            note = ""
        } else {
            fw = fixture.width
            fd = fixture.depth
            note = "（没看到尺寸，按常见 ${fmt(fw)}m × ${fmt(fd)}m 估算）"
        }

        val directOk = room.w >= fw + CLEARANCE && room.d >= fd + CLEARANCE
        val rotatedOk = room.w >= fd + CLEARANCE && room.d >= fw + CLEARANCE

        val text = when {
            directOk -> {
                val side = room.w - fw
                val front = room.d - fd
                "放得下。${room.name}是 ${fmt(room.w)}m × ${fmt(room.d)}m（${fmt(room.area)}㎡），" +
                    "放进 ${fmt(fw)}m × ${fmt(fd)}m 的${fixture.label}后，两侧合计还剩 ${fmt(side)}m，前后还剩 ${fmt(front)}m 活动空间。$note"
            }
            rotatedOk -> {
                val side = room.w - fd
                val front = room.d - fw
                "放得下，建议横过来摆。${room.name}是 ${fmt(room.w)}m × ${fmt(room.d)}m，" +
                    "换向后放进 ${fmt(fw)}m × ${fmt(fd)}m 的${fixture.label}，两侧还剩 ${fmt(side)}m，前后还剩 ${fmt(front)}m。$note"
            }
            else -> {
                "放不下。${room.name}只有 ${fmt(room.w)}m × ${fmt(room.d)}m（${fmt(room.area)}㎡），" +
                    "要放 ${fmt(fw)}m × ${fmt(fd)}m 的${fixture.label}，至少需要 ${fmt(fw + CLEARANCE)}m × ${fmt(fd + CLEARANCE)}m（含走动余量）。$note"
            }
        }
        return QaResult(room.id, text)
    }

    private fun aliasRoom(question: String, plan: FloorPlan): Room? {
        if (question.contains("卧室") || question.contains("睡房")) return plan.room("bedroom")
        if (question.contains("厕所") || question.contains("浴室") || question.contains("卫浴")) {
            return plan.room("bath")
        }
        return null
    }

    private fun fmt(v: Float): String = String.format(Locale.US, "%.1f", v)
}
