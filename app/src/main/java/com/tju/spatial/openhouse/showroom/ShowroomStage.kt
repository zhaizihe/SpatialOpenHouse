package com.tju.spatial.openhouse.showroom

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ImageBasedLightSource
import com.pico.spatial.core.ecs.LoadType
import com.pico.spatial.core.ecs.StageEnvironmentLightingComponent
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.ui.foundation.content.SpatialView
import com.tju.spatial.openhouse.state.ShowroomState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ShowroomStage() {
    SpatialView(
        initial = { content, _ ->
            content.addEntity(buildIblEntity())
            val scene = RoomScene.build(ShowroomState.plan)
            scene.entities.forEach { content.addEntity(it) }
            ShowroomState.attachFloors(scene.floors)
        }
    )

    val selectedRoomId = ShowroomState.selectedRoomId
    LaunchedEffect(selectedRoomId) {
        ShowroomState.applyHighlight()
    }
}

/** 给 Stage 配一张环境光贴图，否则沉浸场景会是一片黑。 */
private suspend fun buildIblEntity(): Entity {
    val iblTexture = withContext(Dispatchers.IO) {
        TextureResource.load(path = "ibl.ktx", loadType = LoadType.FROM_ASSETS)
    }
    val entity = Entity()
    iblTexture.use {
        val source = ImageBasedLightSource.Single(it)
        entity.components.set(StageEnvironmentLightingComponent(source, 8f))
    }
    return entity
}
