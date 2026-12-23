package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.insertOrEditContactAddress
import page.ooooo.geoshare.data.formatters.CoordinateFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import javax.inject.Inject

/**
 * When executed, this output saves a [Point] in the address field of a contact.
 */
class SavePointToContactOutput @Inject constructor(
    override val value: Point,
    private val coordinateConverter: CoordinateConverter,
) : BasicOutput<Point> {
    override val id = "SavePointToContactOutput(value=$value)"
    override val category = OutputCategory.SAVE_TO_CONTACT
    override val smallIcon = ImageVectorIconDescriptor(Icons.Default.AccountBox)

    override suspend fun execute(context: Context) =
        context.insertOrEditContactAddress(
            CoordinateFormatter.formatDecCoords(
                coordinateConverter.toWGS84(value)
            ),
        ).let { success -> if (success) OutputResult.SUCCEEDED else OutputResult.FAILED }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_save_to_contact)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as SavePointToContactOutput
        return value == other.value
    }

    override fun hashCode() = javaClass.hashCode()
}
