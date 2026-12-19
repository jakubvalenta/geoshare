package page.ooooo.geoshare.ui.components

import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.extensions.firstGraphemeOrNull
import page.ooooo.geoshare.data.outputs.CharacterIconDescriptor
import page.ooooo.geoshare.data.outputs.DrawableIconDescriptor
import page.ooooo.geoshare.data.outputs.IconDescriptor
import page.ooooo.geoshare.data.outputs.Output
import page.ooooo.geoshare.data.outputs.PlaceholderIconDescriptor

fun Output<*>.getActivityIcon(appDetails: AppDetails): IconDescriptor? =
    activity?.let { activity ->
        appDetails[activity.packageName]?.icon?.let { DrawableIconDescriptor(it) }
            ?: PlaceholderIconDescriptor
    }

fun Output<*>.getLinkIcon(): IconDescriptor? =
    link?.let { link ->
        CharacterIconDescriptor(link.name.firstGraphemeOrNull())
    }
