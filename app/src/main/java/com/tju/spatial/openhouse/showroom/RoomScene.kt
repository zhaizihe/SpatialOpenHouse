package com.tju.spatial.openhouse.showroom

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3
import com.tju.spatial.openhouse.data.FloorPlan
import com.tju.spatial.openhouse.data.WallSegment

class BuiltScene(
    val entities: List<Entity>,
    val floors: Map<String, PhysicallyBasedMaterial>,
)

/**
 * 用代码把户型"造"出来：地板 + 墙体 + 门洞（上方留过梁）。
 * 全部按米 1:1 建模，地面 y = 0，样板间中心放在用户前方约 4.4m 处。
 */
object RoomScene {
    private const val WALL_HEIGHT = 2.6f
    private const val WALL_THICKNESS = 0.12f
    private const val FLOOR_THICKNESS = 0.06f
    private const val DOOR_HEIGHT = 2.05f
    private const val PLAN_CENTER_Z = -4.4f

    private val WALL_COLOR = Color4(0.94f, 0.93f, 0.89f, 1f)
    private val FLOOR_COLOR = Color4(0.86f, 0.88f, 0.92f, 1f)

    fun build(plan: FloorPlan): BuiltScene {
        val entities = mutableListOf<Entity>()
        val floors = linkedMapOf<String, PhysicallyBasedMaterial>()

        // 地板：每个房间一块，方便单独高亮
        plan.rooms.forEach { room ->
            val material = material(FLOOR_COLOR, roughness = 0.85f)
            val mesh = MeshResource.createBox(Vector3(room.w, FLOOR_THICKNESS, room.d))
            val entity = ModelEntity(mesh, material)
            entity.components[TransformComponent::class.java]?.setPosition(
                Vector3(
                    wx(room.x + room.w / 2f, plan.width),
                    -FLOOR_THICKNESS / 2f,
                    wz(room.z + room.d / 2f, plan.depth),
                )
            )
            entities += entity
            floors[room.id] = material
        }

        // 墙与门洞
        plan.walls.forEach { wall ->
            entities += buildWall(wall, plan)
        }

        return BuiltScene(entities, floors)
    }

    private fun buildWall(wall: WallSegment, plan: FloorPlan): List<Entity> {
        val result = mutableListOf<Entity>()
        val vertical = wall.x1 == wall.x2
        val start = if (vertical) minOf(wall.z1, wall.z2) else minOf(wall.x1, wall.x2)
        val end = if (vertical) maxOf(wall.z1, wall.z2) else maxOf(wall.x1, wall.x2)

        var cursor = start
        wall.openings.sortedBy { it.start }.forEach { opening ->
            val a = opening.start.coerceIn(start, end)
            val b = opening.end.coerceIn(start, end)
            if (a > cursor) {
                result += wallBox(wall, vertical, cursor, a, WALL_HEIGHT, WALL_HEIGHT / 2f, plan)
            }
            if (b > a) {
                val lintelHeight = WALL_HEIGHT - DOOR_HEIGHT
                if (lintelHeight > 0f) {
                    result += wallBox(
                        wall, vertical, a, b,
                        lintelHeight, DOOR_HEIGHT + lintelHeight / 2f, plan,
                    )
                }
            }
            cursor = maxOf(cursor, b)
        }
        if (cursor < end) {
            result += wallBox(wall, vertical, cursor, end, WALL_HEIGHT, WALL_HEIGHT / 2f, plan)
        }
        return result
    }

    private fun wallBox(
        wall: WallSegment,
        vertical: Boolean,
        a: Float,
        b: Float,
        height: Float,
        centerY: Float,
        plan: FloorPlan,
    ): Entity {
        val length = b - a
        val mid = (a + b) / 2f
        val size =
            if (vertical) Vector3(WALL_THICKNESS, height, length)
            else Vector3(length, height, WALL_THICKNESS)
        val position =
            if (vertical) Vector3(wx(wall.x1, plan.width), centerY, wz(mid, plan.depth))
            else Vector3(wx(mid, plan.width), centerY, wz(wall.z1, plan.depth))

        val entity = ModelEntity(
            MeshResource.createBox(size),
            material(WALL_COLOR, roughness = 0.9f),
        )
        entity.components[TransformComponent::class.java]?.setPosition(position)
        return entity
    }

    private fun material(color: Color4, roughness: Float): PhysicallyBasedMaterial =
        PhysicallyBasedMaterial.create(BlendingMode.OPAQUE).apply {
            setBaseColor(color)
            setMetallic(0f)
            setRoughness(roughness)
        }

    /** 户型 x（右为正）→ 世界坐标 */
    private fun wx(planX: Float, planWidth: Float): Float = planX - planWidth / 2f

    /** 户型 z（向下为正）→ 世界坐标（样板间放在用户前方） */
    private fun wz(planZ: Float, planDepth: Float): Float = planZ - planDepth / 2f + PLAN_CENTER_Z
}
