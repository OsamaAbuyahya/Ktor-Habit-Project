package os.abuyahya.habit.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import habit_app.app.shared.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Material Symbols Rounded, as vector drawables in composeResources/drawable. */
enum class HayyaIcon(val resource: DrawableResource, val mirrorsInRtl: Boolean = false) {
    ArrowBack(Res.drawable.ic_arrow_back, mirrorsInRtl = true),
    Logout(Res.drawable.ic_logout, mirrorsInRtl = true),
    Check(Res.drawable.ic_check),
    Error(Res.drawable.ic_error_fill),
    Language(Res.drawable.ic_language),
    Visibility(Res.drawable.ic_visibility),
    VisibilityOff(Res.drawable.ic_visibility_off),
    WifiOff(Res.drawable.ic_wifi_off),
    Add(Res.drawable.ic_add),
    Schedule(Res.drawable.ic_schedule),
    Delete(Res.drawable.ic_delete),
    Refresh(Res.drawable.ic_refresh),
    CloudOff(Res.drawable.ic_cloud_off),
    TodayTab(Res.drawable.ic_check_circle),
    TodayTabSelected(Res.drawable.ic_check_circle_fill),
    ProfileTab(Res.drawable.ic_person),
    ProfileTabSelected(Res.drawable.ic_person_fill),
    CheckCircleFilled(Res.drawable.ic_check_circle_fill),
    RadioUnchecked(Res.drawable.ic_radio_unchecked),
    GroupsTab(Res.drawable.ic_group),
    GroupsTabSelected(Res.drawable.ic_group_fill),
    GroupAdd(Res.drawable.ic_group_add),
    Tag(Res.drawable.ic_tag),
    ChevronForward(Res.drawable.ic_chevron_right, mirrorsInRtl = true),
    PersonAdd(Res.drawable.ic_person_add),
    Share(Res.drawable.ic_share),
    Copy(Res.drawable.ic_content_copy),
    GroupOff(Res.drawable.ic_group_off),
}


@Composable
fun HayyaIconImage(
    icon: HayyaIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalContentColor.current,
) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Icon(
        painter = painterResource(icon.resource),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
            .size(size)
            .then(if (icon.mirrorsInRtl && rtl) Modifier.graphicsLayer { scaleX = -1f } else Modifier),
    )
}
