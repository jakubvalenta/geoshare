package page.ooooo.geoshare.data.inputs

data class MatchedInput<T : Input>(val id: InputId, val input: T, val match: String) {
    override fun toString() = "MatchedInput(input=$id, match=$match)"
}
