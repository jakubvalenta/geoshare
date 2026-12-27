package page.ooooo.geoshare.data.inputs

fun String.decodeBasicHtmlEntities(): String =
    replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
