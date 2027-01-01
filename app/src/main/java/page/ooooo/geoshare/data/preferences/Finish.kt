package page.ooooo.geoshare.data.preferences

import page.ooooo.geoshare.data.outputs.OutputResult

enum class Finish {
    AFTER_ACTION_SUCCEEDED,
    AFTER_ACTION_SUCCEEDED_AND_OPENED_APP,
    NEVER,
}

fun Finish.shouldAppFinish(result: OutputResult): Boolean =
    when (this) {
        Finish.AFTER_ACTION_SUCCEEDED -> when (result) {
            OutputResult.SUCCEEDED -> true
            OutputResult.SUCCEEDED_AND_OPENED_APP -> true
            OutputResult.FAILED -> false
        }

        Finish.AFTER_ACTION_SUCCEEDED_AND_OPENED_APP -> when (result) {
            OutputResult.SUCCEEDED -> false
            OutputResult.SUCCEEDED_AND_OPENED_APP -> true
            OutputResult.FAILED -> false
        }

        Finish.NEVER -> false
    }
