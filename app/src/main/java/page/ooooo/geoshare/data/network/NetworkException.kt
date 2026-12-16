package page.ooooo.geoshare.data.network

import android.content.res.Resources
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.request
import io.ktor.http.HttpHeaders
import page.ooooo.geoshare.R

sealed class NetworkException(cause: Throwable) : Exception(cause) {
    abstract fun getMessage(resources: Resources): String

    open fun getDetails(): String? = null
}

sealed class RecoverableNetworkException(cause: Throwable) : NetworkException(cause)

sealed class UnrecoverableNetworkException(cause: Throwable) : NetworkException(cause)

class UnresolvedAddressNetworkException(cause: Throwable) : RecoverableNetworkException(cause) {
    override fun getMessage(resources: Resources) =
        resources.getString(R.string.network_exception_unresolved_address)
}

class RequestTimeoutNetworkException(cause: Throwable) : RecoverableNetworkException(cause) {
    override fun getMessage(resources: Resources) =
        resources.getString(R.string.network_exception_request_timeout)
}

class SocketTimeoutNetworkException(cause: Throwable) : RecoverableNetworkException(cause) {
    override fun getMessage(resources: Resources) =
        resources.getString(R.string.network_exception_socket_timeout)
}

class ConnectTimeoutNetworkException(cause: Throwable) : RecoverableNetworkException(cause) {
    override fun getMessage(resources: Resources) =
        resources.getString(R.string.network_exception_connect_timeout)
}

class ConnectionClosedNetworkException(cause: Throwable) : RecoverableNetworkException(cause) {
    override fun getMessage(resources: Resources) = resources.getString(R.string.network_exception_eof)
}

class ConnectionRefusedNetworkException(cause: Throwable) : RecoverableNetworkException(cause) {
    override fun getMessage(resources: Resources) =
        resources.getString(R.string.network_exception_connect_exception)
}

class ServerResponseNetworkException(val response: HttpResponse, cause: Throwable) :
    RecoverableNetworkException(cause) {
    override fun getMessage(resources: Resources) =
        resources.getString(R.string.network_exception_server_response_error, response.status.value)
}

class ResponseNetworkException(val response: HttpResponse, cause: Throwable) : UnrecoverableNetworkException(cause) {
    override fun getMessage(resources: Resources) =
        resources.getString(R.string.network_exception_response_error, response.status.value)

    override fun getDetails() = "Request URL: ${response.request.url}"
}

class ContentConvertNetworkException(cause: Throwable) : UnrecoverableNetworkException(cause) {
    override fun getMessage(resources: Resources) =
        resources.getString(R.string.network_exception_content_convert)
}

class TooManyRequestsNetworkException(val response: HttpResponse, cause: Throwable) :
    UnrecoverableNetworkException(cause) {
    override fun getMessage(resources: Resources) =
        response.headers[HttpHeaders.RetryAfter]
            ?.toIntOrNull()
            ?.let { retryAfter ->
                resources.getString(R.string.network_exception_too_many_requests_wait, retryAfter)
            }
            ?: resources.getString(R.string.network_exception_too_many_requests)

    override fun getDetails() = "Request URL: ${response.request.url}"
}

class UnavailableForLegalReasonsNetworkException(val response: HttpResponse, cause: Throwable) :
    UnrecoverableNetworkException(cause) {
        override fun getMessage(resources: Resources) =
            resources.getString(R.string.network_exception_unavailable_for_legal_reasons)

        override fun getDetails() = "Request URL: ${response.request.url}"
    }

class UnauthorizedNetworkException(val response: HttpResponse, cause: Throwable) :
    UnrecoverableNetworkException(cause) {
    override fun getMessage(resources: Resources) =
        resources.getString(R.string.network_exception_unauthorized)

    override fun getDetails() = "Request URL: ${response.request.url}"
}

class UnknownNetworkException(cause: Throwable) : UnrecoverableNetworkException(cause) {
    override fun getMessage(resources: Resources) =
        resources.getString(R.string.network_exception_unknown)

    override fun getDetails() = cause?.stackTraceToString()
}

class MissingHeaderNetworkException : UnrecoverableNetworkException(Throwable()) {
    override fun getMessage(resources: Resources) =
        resources.getString(R.string.conversion_failed_reason_missing_header)
}

class WebViewNetworkException : RecoverableNetworkException(Throwable()) {
    override fun getMessage(resources: Resources) =
        resources.getString(R.string.network_exception_webview)
}
