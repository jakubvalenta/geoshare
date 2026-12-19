package page.ooooo.geoshare.data.preferences

import page.ooooo.geoshare.data.outputs.ActionResult

enum class Finish {
    AFTER_ACTION_SUCCEEDED,
    AFTER_ACTION_SUCCEEDED_AND_OPENED_APP,
    NEVER,
}

fun Finish.shouldAppFinish(result: ActionResult): Boolean =
    when (this) {
        Finish.AFTER_ACTION_SUCCEEDED -> when (result) {
            ActionResult.SUCCEEDED -> true
            ActionResult.SUCCEEDED_AND_OPENED_APP -> true
            ActionResult.FAILED -> false
        }

        Finish.AFTER_ACTION_SUCCEEDED_AND_OPENED_APP -> when (result) {
            ActionResult.SUCCEEDED -> false
            ActionResult.SUCCEEDED_AND_OPENED_APP -> true
            ActionResult.FAILED -> false
        }

        Finish.NEVER -> false
    }
