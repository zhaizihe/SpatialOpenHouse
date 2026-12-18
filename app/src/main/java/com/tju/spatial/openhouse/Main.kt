package com.tju.spatial.openhouse

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.Immersion
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.Stage
import com.tju.spatial.openhouse.showroom.ShowroomStage
import com.tju.spatial.openhouse.ui.OpenHouseApp

const val STAGE_SHOWROOM_ID = "showroom"

fun mainApp(scope: SpatialAppScope) = with(scope) {
    DefaultWindowContainer {
        PicoTheme {
            OpenHouseApp(Modifier.windowConstraints(width = 1280.dp, height = 720.dp))
        }
    }

    Stage(
        id = STAGE_SHOWROOM_ID,
        immersion = Immersion(default = 100, min = 0, max = 100),
    ) {
        PicoTheme { ShowroomStage() }
    }
}
