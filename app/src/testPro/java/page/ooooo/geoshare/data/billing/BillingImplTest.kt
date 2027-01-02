package page.ooooo.geoshare.data.billing

import android.app.Activity
import android.content.Context
import android.content.res.Resources
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.AcknowledgePurchaseResponseListener
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.InAppMessageParams
import com.android.billingclient.api.InAppMessageResponseListener
import com.android.billingclient.api.InAppMessageResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.ProductDetailsResponseListener
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesResponseListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryProductDetailsResult
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.message.Message
import kotlin.time.Duration.Companion.hours

@Suppress("EmptyMethod")
class BillingImplTest {
    private val resources: Resources = mock {
        on { getString(R.string.app_name_pro) } doReturn "GeoShare Pro"
        on { getString(R.string.billing_offers_error) } doReturn "Failed to fetch offers"
        on { getString(R.string.billing_purchase_error_cancelled) } doReturn "Purchase cancelled"
        on { getString(R.string.billing_purchase_error_insufficient_funds) } doReturn "Insufficient funds"
        on { getString(R.string.billing_purchase_error_unknown) } doReturn "Failed to make purchase"
        on { getString(R.string.billing_purchase_error_user_ineligible) } doReturn "You are not eligible for this offer"
        on { getString(R.string.billing_setup_error_unknown) } doReturn "Failed to fetch purchases"
        on { getString(R.string.billing_unavailable) } doReturn "Google Play is not available on this device"
        on { getString(eq(R.string.billing_purchase_success), any()) } doReturn "Thanks for buying GeoShare Pro"
    }
    private val context: Context = mock()

    @Test
    fun status_whenStartConnectionIsNotCalled_isLoading() {
        val purchaseTimeValue = System.currentTimeMillis()
        val billingClient = object : FakeBillingClient() {
            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn "test_lifetime"
                    on { isAutoRenewing } doReturn false
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        assertTrue(billingImpl.status.value is BillingStatus.Loading)
    }

    @Test
    fun status_whenBillingSetupResponseIsError_isLoading() {
        val purchaseTimeValue = System.currentTimeMillis()
        for ((responseCode, expectedMessageText) in listOf(
            Pair(
                BillingClient.BillingResponseCode.BILLING_UNAVAILABLE,
                "Google Play is not available on this device",
            ),
            Pair(
                BillingClient.BillingResponseCode.ERROR,
                "Failed to fetch purchases",
            ),
        )) {
            val billingClient = object : FakeBillingClient() {
                override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                    val product = mock<Purchase.Product> {
                        on { productId } doReturn "test_lifetime"
                        on { isAutoRenewing } doReturn false
                    }
                    p1.onQueryPurchasesResponse(
                        BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                        listOf(
                            mock<Purchase> {
                                on { productsList } doReturn listOf(product)
                                on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                                on { purchaseTime } doReturn purchaseTimeValue
                                on { purchaseToken } doReturn "test_purchased"
                            },
                        )
                    )
                }

                override fun startConnection(p0: BillingClientStateListener) {
                    p0.onBillingSetupFinished(
                        BillingResult.newBuilder().setResponseCode(responseCode).build()
                    )
                }
            }
            val billingClientBuilder = FakeBillingClientBuilder(billingClient)
            val billingImpl = BillingImpl(
                context,
                billingClientBuilder,
                products = persistentListOf(
                    BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                    BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
                ),
                resources = resources,
                log = FakeLog,
            )
            billingImpl.startConnection()
            assertTrue(billingImpl.status.value is BillingStatus.Loading)
            assertEquals(
                Message(expectedMessageText, isError = true),
                billingImpl.message.value,
            )
        }
    }

    @Test
    fun status_whenPurchasesResponseIsError_isLoading() {
        val purchaseTimeValue = System.currentTimeMillis()
        val billingClient = object : FakeBillingClient() {
            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn "test_lifetime"
                    on { isAutoRenewing } doReturn false
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.ERROR).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        billingImpl.startConnection()
        assertTrue(billingImpl.status.value is BillingStatus.Loading)
        assertEquals(
            Message("Failed to make purchase", isError = true),
            billingImpl.message.value,
        )
    }

    @Test
    fun status_whenPurchasesResponseContainsKnownProductWithStatePurchased_isPurchased() = runTest {
        val purchaseTimeValue = System.currentTimeMillis()
        val billingClient = object : FakeBillingClient() {
            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn "test_lifetime"
                    on { isAutoRenewing } doReturn false
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        billingImpl.startConnection()
        assertEquals(
            BillingStatus.Purchased(
                product = billingImpl.products.first { it.id == "test_lifetime" },
                expired = false,
                refundable = true,
                token = "test_purchased",
            ),
            billingImpl.status.value,
        )
    }

    @Test
    fun status_whenPurchasesResponseContainsProductWithAutoRenewingFalse_isPurchasedAndExpired() {
        val purchaseTimeValue = System.currentTimeMillis()
        val billingClient = object : FakeBillingClient() {
            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn "test_monthly"
                    on { isAutoRenewing } doReturn false
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        billingImpl.startConnection()
        assertEquals(
            BillingStatus.Purchased(
                product = billingImpl.products.first { it.id == "test_monthly" },
                expired = true,
                refundable = true,
                token = "test_purchased",
            ),
            billingImpl.status.value,
        )
    }

    @Test
    fun status_whenPurchasesResponseContainsProductWithOldPurchaseTime_isPurchasedAndNotRefundable() {
        val purchaseTimeValue = System.currentTimeMillis() - 49.hours.inWholeMilliseconds
        val billingClient = object : FakeBillingClient() {
            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn "test_lifetime"
                    on { isAutoRenewing } doReturn false
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        billingImpl.startConnection()
        assertEquals(
            BillingStatus.Purchased(
                product = billingImpl.products.first { it.id == "test_lifetime" },
                expired = false,
                refundable = false,
                token = "test_purchased",
            ),
            billingImpl.status.value,
        )
    }

    @Test
    fun status_whenPurchasesResponseContainsKnownProductWithStatePending_isPending() {
        val purchaseTimeValue = System.currentTimeMillis()
        val billingClient = object : FakeBillingClient() {
            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn "spam"
                    on { isAutoRenewing } doReturn false
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.PENDING
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        billingImpl.startConnection()
        assertTrue(billingImpl.status.value is BillingStatus.Pending)
    }

    @Test
    fun status_whenPurchasesResponseContainsProductWithStateUnspecified_isNotPurchased() {
        val purchaseTimeValue = System.currentTimeMillis()
        val billingClient = object : FakeBillingClient() {
            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn "test_lifetime"
                    on { isAutoRenewing } doReturn false
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.UNSPECIFIED_STATE
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        billingImpl.startConnection()
        assertTrue(billingImpl.status.value is BillingStatus.NotPurchased)
    }

    @Test
    fun status_whenPurchasesResponseContainsKnownAndUnknownProducts_isPurchased() {
        val purchaseTimeValue = System.currentTimeMillis()
        val billingClient = object : FakeBillingClient() {
            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val productSpam1 = mock<Purchase.Product> {
                    on { productId } doReturn "spam_1"
                    on { isAutoRenewing } doReturn false
                }
                val productMonthly = mock<Purchase.Product> {
                    on { productId } doReturn "test_monthly"
                    on { isAutoRenewing } doReturn true
                }
                val productSpam2 = mock<Purchase.Product> {
                    on { productId } doReturn "spam_2"
                    on { isAutoRenewing } doReturn false
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(productSpam1)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                        mock<Purchase> {
                            on { productsList } doReturn listOf(productMonthly)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                        mock<Purchase> {
                            on { productsList } doReturn listOf(productSpam2)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        billingImpl.startConnection()
        assertEquals(
            BillingStatus.Purchased(
                product = billingImpl.products.first { it.id == "test_monthly" },
                expired = false,
                refundable = true,
                token = "test_purchased",
            ),
            billingImpl.status.value,
        )
    }

    @Test
    fun status_whenPurchasesResponseDoesNotContainKnownProduct_isNotPurchased() {
        val purchaseTimeValue = System.currentTimeMillis()
        val billingClient = object : FakeBillingClient() {
            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn "spam"
                    on { isAutoRenewing } doReturn false
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        billingImpl.startConnection()
        assertTrue(billingImpl.status.value is BillingStatus.NotPurchased)
    }

    @Test
    fun status_whenFirstPurchasesResponseContainsKnownProductAndSecondResponseDoesNotContainKnownProduct_isPurchased() {
        val purchaseTimeValue = System.currentTimeMillis()
        val responseProductIds = listOf(
            "test_lifetime",
            "spam",
        ).iterator()
        val billingClient = object : FakeBillingClient() {
            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn responseProductIds.next()
                    on { isAutoRenewing } doReturn false
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        billingImpl.startConnection()
        assertEquals(
            BillingStatus.Purchased(
                product = billingImpl.products.first { it.id == "test_lifetime" },
                expired = false,
                refundable = true,
                token = "test_purchased",
            ),
            billingImpl.status.value,
        )
    }

    @Test
    fun status_whenFirstPurchasesResponseDoesNotContainKnownProductAndSecondResponseContainsPendingProduct_isPending() {
        val purchaseTimeValue = System.currentTimeMillis()
        val responsePurchaseStates = listOf(
            Purchase.PurchaseState.UNSPECIFIED_STATE,
            Purchase.PurchaseState.PENDING,
        ).iterator()
        val billingClient = object : FakeBillingClient() {
            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn "test_lifetime"
                    on { isAutoRenewing } doReturn false
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn responsePurchaseStates.next()
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        billingImpl.startConnection()
        assertTrue(billingImpl.status.value is BillingStatus.Pending)
    }

    @Test
    fun status_whenFirstPurchasesResponseContainsKnownProductAndResponseAfterStartConnectionDoesNotContainKnownProduct_isNotPurchased() {
        val purchaseTimeValue = System.currentTimeMillis()
        val responseProductIds = listOf(
            // First startConnection() call
            "test_lifetime",
            "spam",
            // Second startConnection() call
            "spam",
            "spam",
        ).iterator()
        val billingClient = object : FakeBillingClient() {
            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn responseProductIds.next()
                    on { isAutoRenewing } doReturn false
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        billingImpl.startConnection()
        billingImpl.startConnection()
        assertTrue(billingImpl.status.value is BillingStatus.NotPurchased)
    }

    @Test
    fun queryOffers_whenProductDetailsResponseThrowsException_returnsEmptyList() = runTest {
        val billingClient = object : FakeBillingClient() {
            override fun queryProductDetailsAsync(
                p0: QueryProductDetailsParams,
                p1: ProductDetailsResponseListener,
            ) {
                throw Exception()
            }

            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
            }

            override fun startConnection(p0: BillingClientStateListener) {}
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        billingImpl.startConnection()
        assertEquals(
            BillingOffers.Done(persistentListOf()),
            billingImpl.queryOffers(),
        )
        assertEquals(
            Message("Failed to fetch offers", isError = true),
            billingImpl.message.value,
        )
    }

    @Test
    fun queryOffers_whenProductDetailsResponseContainsNoProductDetails_returnsEmptyList() = runTest {
        val responseProductDetailsLists = listOf(
            emptyList<ProductDetails>(),
            emptyList(),
        ).iterator()
        val billingClient = object : FakeBillingClient() {
            override fun queryProductDetailsAsync(
                p0: QueryProductDetailsParams,
                p1: ProductDetailsResponseListener,
            ) {
                p1.onProductDetailsResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    QueryProductDetailsResult.create(
                        responseProductDetailsLists.next(),
                        emptyList(),
                    )
                )
            }

            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
            }

            override fun startConnection(p0: BillingClientStateListener) {}
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        assertEquals(
            BillingOffers.Done(persistentListOf()),
            billingImpl.queryOffers(),
        )
        assertNull(billingImpl.message.value)
    }

    @Test
    fun queryOffers_whenProductDetailsResponseContainsNoOffers_returnsEmptyList() = runTest {
        val responseProductDetailsLists = listOf(
            listOf(
                mock<ProductDetails> {
                    on { productId } doReturn "test_lifetime"
                    on { oneTimePurchaseOfferDetailsList } doReturn emptyList()
                },
                mock<ProductDetails> {
                    on { productId } doReturn "test_monthly"
                    on { oneTimePurchaseOfferDetails } doReturn null
                },
            ),
            listOf(
                mock<ProductDetails> {
                    on { productId } doReturn "test_monthly"
                    on { subscriptionOfferDetails } doReturn null
                },
            ),
        ).iterator()
        val billingClient = object : FakeBillingClient() {
            override fun queryProductDetailsAsync(
                p0: QueryProductDetailsParams,
                p1: ProductDetailsResponseListener,
            ) {
                p1.onProductDetailsResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    QueryProductDetailsResult.create(
                        responseProductDetailsLists.next(),
                        emptyList(),
                    )
                )
            }

            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
            }

            override fun startConnection(p0: BillingClientStateListener) {}
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
            ),
            resources = resources,
            log = FakeLog,
        )
        assertEquals(
            BillingOffers.Done(persistentListOf()),
            billingImpl.queryOffers(),
        )
        assertNull(billingImpl.message.value)
    }

    @Test
    fun queryOffers_whenBillingProductsContainsOnlyDonation_returnsEmptyList() = runTest {
        val responseProductDetailsLists = listOf(
            listOf(
                mock<ProductDetails.OneTimePurchaseOfferDetails> {
                    on { offerToken } doReturn "offer_lifetime_details"
                    on { formattedPrice } doReturn "$3.33"
                }.let { oneTimePurchaseOfferDetailsParam ->
                    mock<ProductDetails> {
                        on { productId } doReturn "test_donation"
                        on { oneTimePurchaseOfferDetails } doReturn oneTimePurchaseOfferDetailsParam
                    }
                },
            ),
            emptyList(),
        ).iterator()
        val billingClient = object : FakeBillingClient() {
            override fun queryProductDetailsAsync(
                p0: QueryProductDetailsParams,
                p1: ProductDetailsResponseListener,
            ) {
                p1.onProductDetailsResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    QueryProductDetailsResult.create(
                        responseProductDetailsLists.next(),
                        emptyList(),
                    )
                )
            }

            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
            }

            override fun startConnection(p0: BillingClientStateListener) {}
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_donation", BillingProduct.Type.DONATION),
            ),
            resources = resources,
            log = FakeLog,
        )
        assertEquals(
            BillingOffers.Done(persistentListOf()),
            billingImpl.queryOffers(),
        )
        assertNull(billingImpl.message.value)
    }

    @Test
    fun queryOffers_whenProductDetailsResponseContainsSeveralProductDetailsWithSeveralOffers_returnsListOfAllOffers() =
        runTest {
            val responseProductDetailsLists = listOf(
                listOf(
                    mock<ProductDetails.OneTimePurchaseOfferDetails> {
                        on { offerToken } doReturn "offer_lifetime_details_list"
                        on { formattedPrice } doReturn "$1"
                    }.let { oneTimePurchaseOfferDetails ->
                        mock<ProductDetails> {
                            on { productId } doReturn "test_lifetime"
                            on { oneTimePurchaseOfferDetailsList } doReturn listOf(oneTimePurchaseOfferDetails)
                        }
                    },
                    mock<ProductDetails.OneTimePurchaseOfferDetails> {
                        on { offerToken } doReturn "offer_lifetime_details"
                        on { formattedPrice } doReturn "$3.33"
                    }.let { oneTimePurchaseOfferDetailsParam ->
                        mock<ProductDetails> {
                            on { productId } doReturn "test_monthly"
                            on { oneTimePurchaseOfferDetails } doReturn oneTimePurchaseOfferDetailsParam
                        }
                    },
                ),
                listOf(
                    mock<ProductDetails.PricingPhase> {
                        on { billingPeriod } doReturn "P1M"
                        on { formattedPrice } doReturn "$99.90"
                        on { recurrenceMode } doReturn ProductDetails.RecurrenceMode.INFINITE_RECURRING
                    }.let { pricingPhase ->
                        mock<ProductDetails.PricingPhases> {
                            on { pricingPhaseList } doReturn listOf(pricingPhase)
                        }
                    }.let { pricingPhasesParam ->
                        mock<ProductDetails.SubscriptionOfferDetails> {
                            on { offerToken } doReturn "offer_monthly_details"
                            on { pricingPhases } doReturn pricingPhasesParam
                        }
                    }.let { subscriptionOfferDetailsParam ->
                        mock<ProductDetails> {
                            on { productId } doReturn "test_monthly"
                            on { subscriptionOfferDetails } doReturn listOf(subscriptionOfferDetailsParam)
                        }
                    },
                ),
            ).iterator()
            val billingClient = object : FakeBillingClient() {
                override fun queryProductDetailsAsync(
                    p0: QueryProductDetailsParams,
                    p1: ProductDetailsResponseListener,
                ) {
                    p1.onProductDetailsResponse(
                        BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                        QueryProductDetailsResult.create(
                            responseProductDetailsLists.next(),
                            emptyList(),
                        )
                    )
                }

                override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                }

                override fun startConnection(p0: BillingClientStateListener) {}
            }
            val billingClientBuilder = FakeBillingClientBuilder(billingClient)
            val billingImpl = BillingImpl(
                context,
                billingClientBuilder,
                products = persistentListOf(
                    BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                    BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
                ),
                resources = resources,
                log = FakeLog,
            )
            assertEquals(
                BillingOffers.Done(
                    persistentListOf(
                        Offer("offer_lifetime_details_list", "$1", Offer.Period.ONE_TIME, "test_lifetime"),
                        Offer("offer_lifetime_details", "$3.33", Offer.Period.ONE_TIME, "test_monthly"),
                        Offer("offer_monthly_details", "$99.90", Offer.Period.MONTHLY, "test_monthly"),
                    )
                ),
                billingImpl.queryOffers(),
            )
        }

    @Test
    fun queryOffers_whenProductDetailsResponseContainsWeeklyOrFiniteSubscriptions_returnsListOfOnlyMonthlyInfiniteOffers() =
        runTest {
            val responseProductDetailsLists = listOf(
                emptyList(),
                listOf(
                    mock<ProductDetails.PricingPhase> {
                        on { billingPeriod } doReturn "P11"
                        on { formattedPrice } doReturn "$1"
                        on { recurrenceMode } doReturn ProductDetails.RecurrenceMode.INFINITE_RECURRING
                    }.let { pricingPhase ->
                        mock<ProductDetails.PricingPhases> {
                            on { pricingPhaseList } doReturn listOf(pricingPhase)
                        }
                    }.let { pricingPhasesParam ->
                        mock<ProductDetails.SubscriptionOfferDetails> {
                            on { offerToken } doReturn "offer_weekly_infinite"
                            on { pricingPhases } doReturn pricingPhasesParam
                        }
                    }.let { subscriptionOfferDetailsParam ->
                        mock<ProductDetails> {
                            on { productId } doReturn "test_lifetime"
                            on { subscriptionOfferDetails } doReturn listOf(subscriptionOfferDetailsParam)
                        }
                    },
                    mock<ProductDetails.PricingPhase> {
                        on { billingPeriod } doReturn "P1M"
                        on { formattedPrice } doReturn "$2"
                        on { recurrenceMode } doReturn ProductDetails.RecurrenceMode.FINITE_RECURRING
                    }.let { pricingPhase ->
                        mock<ProductDetails.PricingPhases> {
                            on { pricingPhaseList } doReturn listOf(pricingPhase)
                        }
                    }.let { pricingPhasesParam ->
                        mock<ProductDetails.SubscriptionOfferDetails> {
                            on { offerToken } doReturn "offer_monthly_finite"
                            on { pricingPhases } doReturn pricingPhasesParam
                        }
                    }.let { subscriptionOfferDetailsParam ->
                        mock<ProductDetails> {
                            on { productId } doReturn "test_lifetime"
                            on { subscriptionOfferDetails } doReturn listOf(subscriptionOfferDetailsParam)
                        }
                    },
                    mock<ProductDetails.PricingPhase> {
                        on { billingPeriod } doReturn "P1M"
                        on { formattedPrice } doReturn "$3"
                        on { recurrenceMode } doReturn ProductDetails.RecurrenceMode.INFINITE_RECURRING
                    }.let { pricingPhase ->
                        mock<ProductDetails.PricingPhases> {
                            on { pricingPhaseList } doReturn listOf(pricingPhase)
                        }
                    }.let { pricingPhasesParam ->
                        mock<ProductDetails.SubscriptionOfferDetails> {
                            on { offerToken } doReturn "offer_monthly_infinite"
                            on { pricingPhases } doReturn pricingPhasesParam
                        }
                    }.let { subscriptionOfferDetailsParam ->
                        mock<ProductDetails> {
                            on { productId } doReturn "test_lifetime"
                            on { subscriptionOfferDetails } doReturn listOf(subscriptionOfferDetailsParam)
                        }
                    },
                ),
            ).iterator()
            val billingClient = object : FakeBillingClient() {
                override fun queryProductDetailsAsync(
                    p0: QueryProductDetailsParams,
                    p1: ProductDetailsResponseListener,
                ) {
                    p1.onProductDetailsResponse(
                        BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                        QueryProductDetailsResult.create(
                            responseProductDetailsLists.next(),
                            emptyList(),
                        )
                    )
                }

                override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                }

                override fun startConnection(p0: BillingClientStateListener) {}
            }
            val billingClientBuilder = FakeBillingClientBuilder(billingClient)
            val billingImpl = BillingImpl(
                context,
                billingClientBuilder,
                products = persistentListOf(
                    BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                    BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
                ),
                resources = resources,
                log = FakeLog,
            )
            assertEquals(
                BillingOffers.Done(
                    persistentListOf(
                        Offer("offer_monthly_infinite", "$3", Offer.Period.MONTHLY, "test_lifetime"),
                    )
                ),
                billingImpl.queryOffers(),
            )
        }

    @Test
    fun launchBillingFlow_whenOfferTokenIsNotKnown_setsErrorMessage() = runTest {
        val responseProductDetailsLists = listOf(
            listOf(
                mock<ProductDetails.OneTimePurchaseOfferDetails> {
                    on { offerToken } doReturn "offer_lifetime_details"
                    on { formattedPrice } doReturn "$3.33"
                }.let { oneTimePurchaseOfferDetailsParam ->
                    mock<ProductDetails> {
                        on { productId } doReturn "test_lifetime"
                        on { oneTimePurchaseOfferDetails } doReturn oneTimePurchaseOfferDetailsParam
                    }
                },
            ),
            emptyList(),
        ).iterator()
        val billingClient = object : FakeBillingClient() {
            override fun acknowledgePurchase(
                p0: AcknowledgePurchaseParams,
                p1: AcknowledgePurchaseResponseListener,
            ) {
            }

            override fun launchBillingFlow(p0: Activity, p1: BillingFlowParams): BillingResult {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn "test_lifetime"
                    on { isAutoRenewing } doReturn false
                }
                purchasesUpdatedListener?.onPurchasesUpdated(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn System.currentTimeMillis()
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
                return BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
            }

            override fun queryProductDetailsAsync(
                p0: QueryProductDetailsParams,
                p1: ProductDetailsResponseListener,
            ) {
                p1.onProductDetailsResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    QueryProductDetailsResult.create(
                        responseProductDetailsLists.next(),
                        emptyList(),
                    )
                )
            }

            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
            }

            override fun startConnection(p0: BillingClientStateListener) {}
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
            ),
            resources = resources,
            log = FakeLog,
        )
        billingImpl.launchBillingFlow(mock(), "spam")
        assertTrue(billingImpl.status.value is BillingStatus.Loading)
        assertEquals(
            Message("Failed to make purchase", isError = true),
            billingImpl.message.value,
        )
    }

    @Test
    fun launchBillingFlow_whenOfferTokenIsKnownAndLaunchResponseIsError_setsErrorMessage() = runTest {
        val responseProductDetailsLists = listOf(
            listOf(
                mock<ProductDetails.OneTimePurchaseOfferDetails> {
                    on { offerToken } doReturn "offer_lifetime_details"
                    on { formattedPrice } doReturn "$3.33"
                }.let { oneTimePurchaseOfferDetailsParam ->
                    mock<ProductDetails> {
                        on { productId } doReturn "test_lifetime"
                        on { oneTimePurchaseOfferDetails } doReturn oneTimePurchaseOfferDetailsParam
                        on { packageName } doReturn "test_package_name"
                    }
                },
            ),
            emptyList(),
        ).iterator()
        val billingClient = object : FakeBillingClient() {
            override fun acknowledgePurchase(
                p0: AcknowledgePurchaseParams,
                p1: AcknowledgePurchaseResponseListener,
            ) {
            }

            override fun launchBillingFlow(p0: Activity, p1: BillingFlowParams): BillingResult {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn "test_lifetime"
                    on { isAutoRenewing } doReturn false
                }
                purchasesUpdatedListener?.onPurchasesUpdated(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn System.currentTimeMillis()
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
                return BillingResult.newBuilder().setResponseCode(BillingResponseCode.ERROR).build()
            }

            override fun queryProductDetailsAsync(
                p0: QueryProductDetailsParams,
                p1: ProductDetailsResponseListener,
            ) {
                p1.onProductDetailsResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    QueryProductDetailsResult.create(
                        responseProductDetailsLists.next(),
                        emptyList(),
                    )
                )
            }

            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
            }

            override fun startConnection(p0: BillingClientStateListener) {}
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
            ),
            productDetailsParamsBuilder = { FakeProductDetailsParamsBuilder() },
            billingFlowParamsBuilder = { FakeBillingFlowParamsBuilder() },
            resources = resources,
            log = FakeLog,
        )
        billingImpl.launchBillingFlow(mock(), "offer_lifetime_details")
        assertTrue(billingImpl.status.value is BillingStatus.Purchased)
        assertEquals(
            Message("Failed to make purchase", isError = true),
            billingImpl.message.value,
        )
    }

    @Test
    fun launchBillingFlow_whenOfferTokenIsKnownAndPurchasesUpdatedResponseIsError_setsErrorMessage() = runTest {
        for ((responseCode, subResponseCode, expectedMessageText) in listOf(
            Triple(
                BillingClient.BillingResponseCode.USER_CANCELED,
                BillingClient.OnPurchasesUpdatedSubResponseCode.NO_APPLICABLE_SUB_RESPONSE_CODE,
                "Purchase cancelled",
            ),
            Triple(
                BillingClient.BillingResponseCode.ERROR,
                BillingClient.OnPurchasesUpdatedSubResponseCode.NO_APPLICABLE_SUB_RESPONSE_CODE,
                "Failed to make purchase",
            ),
            Triple(
                BillingClient.BillingResponseCode.ERROR,
                BillingClient.OnPurchasesUpdatedSubResponseCode.PAYMENT_DECLINED_DUE_TO_INSUFFICIENT_FUNDS,
                "Insufficient funds",
            ),
            Triple(
                BillingClient.BillingResponseCode.ERROR,
                BillingClient.OnPurchasesUpdatedSubResponseCode.USER_INELIGIBLE,
                "You are not eligible for this offer",
            )
        )) {
            val responseProductDetailsLists = listOf(
                listOf(
                    mock<ProductDetails.OneTimePurchaseOfferDetails> {
                        on { offerToken } doReturn "offer_lifetime_details"
                        on { formattedPrice } doReturn "$3.33"
                    }.let { oneTimePurchaseOfferDetailsParam ->
                        mock<ProductDetails> {
                            on { productId } doReturn "test_lifetime"
                            on { oneTimePurchaseOfferDetails } doReturn oneTimePurchaseOfferDetailsParam
                        }
                    },
                ),
                emptyList(),
            ).iterator()
            val billingClient = object : FakeBillingClient() {
                override fun acknowledgePurchase(
                    p0: AcknowledgePurchaseParams,
                    p1: AcknowledgePurchaseResponseListener,
                ) {
                }

                override fun launchBillingFlow(p0: Activity, p1: BillingFlowParams): BillingResult {
                    val product = mock<Purchase.Product> {
                        on { productId } doReturn "test_lifetime"
                        on { isAutoRenewing } doReturn false
                    }
                    purchasesUpdatedListener?.onPurchasesUpdated(
                        BillingResult
                            .newBuilder()
                            .setResponseCode(responseCode)
                            .setOnPurchasesUpdatedSubResponseCode(subResponseCode)
                            .build(),
                        listOf(
                            mock<Purchase> {
                                on { productsList } doReturn listOf(product)
                                on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                                on { purchaseTime } doReturn System.currentTimeMillis()
                                on { purchaseToken } doReturn "test_purchased"
                            },
                        )
                    )
                    return BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                }

                override fun queryProductDetailsAsync(
                    p0: QueryProductDetailsParams,
                    p1: ProductDetailsResponseListener,
                ) {
                    p1.onProductDetailsResponse(
                        BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                        QueryProductDetailsResult.create(
                            responseProductDetailsLists.next(),
                            emptyList(),
                        )
                    )
                }

                override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                }

                override fun startConnection(p0: BillingClientStateListener) {}
            }
            val billingClientBuilder = FakeBillingClientBuilder(billingClient)
            val billingImpl = BillingImpl(
                context,
                billingClientBuilder,
                products = persistentListOf(
                    BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                ),
                productDetailsParamsBuilder = { FakeProductDetailsParamsBuilder() },
                billingFlowParamsBuilder = { FakeBillingFlowParamsBuilder() },
                resources = resources,
                log = FakeLog,
            )
            billingImpl.launchBillingFlow(mock(), "offer_lifetime_details")
            assertTrue(billingImpl.status.value is BillingStatus.Loading)
            assertEquals(
                Message(expectedMessageText, isError = true),
                billingImpl.message.value,
            )
        }
    }

    @Test
    fun launchBillingFlow_whenOfferTokenIsKnownAndPurchasesUpdatedResponseIsOk_acknowledgesEachPurchasedPurchase() =
        runTest {
            val responseProductDetailsLists = listOf(
                listOf(
                    mock<ProductDetails.OneTimePurchaseOfferDetails> {
                        on { offerToken } doReturn "offer_lifetime_details"
                        on { formattedPrice } doReturn "$3.33"
                    }.let { oneTimePurchaseOfferDetailsParam ->
                        mock<ProductDetails> {
                            on { productId } doReturn "test_lifetime"
                            on { oneTimePurchaseOfferDetails } doReturn oneTimePurchaseOfferDetailsParam
                        }
                    },
                ),
                emptyList(),
            ).iterator()
            val acknowledgedPurchaseParamsList = mutableListOf<AcknowledgePurchaseParams>()
            val billingClient = object : FakeBillingClient() {
                override fun acknowledgePurchase(
                    p0: AcknowledgePurchaseParams,
                    p1: AcknowledgePurchaseResponseListener,
                ) {
                    acknowledgedPurchaseParamsList.add(p0)
                }

                override fun launchBillingFlow(p0: Activity, p1: BillingFlowParams): BillingResult {
                    val product = mock<Purchase.Product> {
                        on { productId } doReturn "test_lifetime"
                        on { isAutoRenewing } doReturn false
                    }
                    purchasesUpdatedListener?.onPurchasesUpdated(
                        BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                        listOf(
                            mock<Purchase> {
                                on { productsList } doReturn listOf(product)
                                on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                                on { purchaseTime } doReturn System.currentTimeMillis()
                                on { purchaseToken } doReturn "test_purchased_1"
                                on { isAcknowledged } doReturn false
                            },
                            mock<Purchase> {
                                on { productsList } doReturn listOf(product)
                                on { purchaseState } doReturn Purchase.PurchaseState.PENDING
                                on { purchaseTime } doReturn System.currentTimeMillis()
                                on { purchaseToken } doReturn "test_pending"
                                on { isAcknowledged } doReturn false
                            },
                            mock<Purchase> {
                                on { productsList } doReturn listOf(product)
                                on { purchaseState } doReturn Purchase.PurchaseState.UNSPECIFIED_STATE
                                on { purchaseTime } doReturn System.currentTimeMillis()
                                on { purchaseToken } doReturn "test_unspecified_state"
                                on { isAcknowledged } doReturn false
                            },
                            mock<Purchase> {
                                on { productsList } doReturn listOf(product)
                                on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                                on { purchaseTime } doReturn System.currentTimeMillis()
                                on { purchaseToken } doReturn "test_purchased_2"
                                on { isAcknowledged } doReturn false
                            },
                            mock<Purchase> {
                                on { productsList } doReturn listOf(product)
                                on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                                on { purchaseTime } doReturn System.currentTimeMillis()
                                on { purchaseToken } doReturn "test_purchased_acknowledged"
                                on { isAcknowledged } doReturn true
                            },
                        )
                    )
                    return BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                }

                override fun queryProductDetailsAsync(
                    p0: QueryProductDetailsParams,
                    p1: ProductDetailsResponseListener,
                ) {
                    p1.onProductDetailsResponse(
                        BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                        QueryProductDetailsResult.create(
                            responseProductDetailsLists.next(),
                            emptyList(),
                        )
                    )
                }

                override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                }

                override fun startConnection(p0: BillingClientStateListener) {}
            }
            val billingClientBuilder = FakeBillingClientBuilder(billingClient)
            val billingImpl = BillingImpl(
                context,
                billingClientBuilder,
                products = persistentListOf(
                    BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                ),
                productDetailsParamsBuilder = { FakeProductDetailsParamsBuilder() },
                billingFlowParamsBuilder = { FakeBillingFlowParamsBuilder() },
                resources = resources,
                log = FakeLog,
            )
            billingImpl.launchBillingFlow(mock(), "offer_lifetime_details")
            assertEquals(
                listOf("test_purchased_1", "test_purchased_2"),
                acknowledgedPurchaseParamsList.map { it.purchaseToken },
            )
            assertTrue(billingImpl.status.value is BillingStatus.Purchased)
            assertEquals(
                Message("Thanks for buying GeoShare Pro"),
                billingImpl.message.value,
            )
        }

    @Test
    fun launchBillingFlow_whenOfferTokenIsKnownAndPurchasesUpdatedResponseIsOkAndProductIsPurchased_setsStatusToPurchased() =
        runTest {
            val responseProductDetailsLists = listOf(
                listOf(
                    mock<ProductDetails.OneTimePurchaseOfferDetails> {
                        on { offerToken } doReturn "offer_lifetime_details"
                        on { formattedPrice } doReturn "$3.33"
                    }.let { oneTimePurchaseOfferDetailsParam ->
                        mock<ProductDetails> {
                            on { productId } doReturn "test_lifetime"
                            on { oneTimePurchaseOfferDetails } doReturn oneTimePurchaseOfferDetailsParam
                        }
                    },
                ),
                emptyList(),
            ).iterator()
            val acknowledgedPurchaseParamsList = mutableListOf<AcknowledgePurchaseParams>()
            val billingClient = object : FakeBillingClient() {

                override fun acknowledgePurchase(
                    p0: AcknowledgePurchaseParams,
                    p1: AcknowledgePurchaseResponseListener,
                ) {
                    acknowledgedPurchaseParamsList.add(p0)
                }

                override fun launchBillingFlow(p0: Activity, p1: BillingFlowParams): BillingResult {
                    val product = mock<Purchase.Product> {
                        on { productId } doReturn "test_lifetime"
                        on { isAutoRenewing } doReturn false
                    }
                    purchasesUpdatedListener?.onPurchasesUpdated(
                        BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                        listOf(
                            mock<Purchase> {
                                on { productsList } doReturn listOf(product)
                                on { purchaseToken } doReturn "test_purchased"
                                on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                                on { purchaseTime } doReturn System.currentTimeMillis()
                                on { isAcknowledged } doReturn false
                            },
                        )
                    )
                    return BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                }

                override fun queryProductDetailsAsync(
                    p0: QueryProductDetailsParams,
                    p1: ProductDetailsResponseListener,
                ) {
                    p1.onProductDetailsResponse(
                        BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                        QueryProductDetailsResult.create(
                            responseProductDetailsLists.next(),
                            emptyList(),
                        )
                    )
                }

                override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                }

                override fun startConnection(p0: BillingClientStateListener) {}
            }
            val billingClientBuilder = FakeBillingClientBuilder(billingClient)
            val billingImpl = BillingImpl(
                context,
                billingClientBuilder,
                products = persistentListOf(
                    BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                ),
                productDetailsParamsBuilder = { FakeProductDetailsParamsBuilder() },
                billingFlowParamsBuilder = { FakeBillingFlowParamsBuilder() },
                resources = resources,
                log = FakeLog,
            )
            billingImpl.launchBillingFlow(mock(), "offer_lifetime_details")
            assertEquals(
                BillingStatus.Purchased(
                    BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                    expired = false,
                    refundable = true,
                    token = "test_purchased",
                ),
                billingImpl.status.value,
            )
            assertEquals(
                Message("Thanks for buying GeoShare Pro"),
                billingImpl.message.value,
            )
        }

    @Test
    fun launchBillingFlow_whenOfferTokenIsKnownAndPurchasesUpdatedResponseIsOkAndProductIsPurchasedAndSubscriptionAndOld_setsStatusToPurchasedAndSubscriptionAndNotRefundable() =
        runTest {
            val responseProductDetailsLists = listOf(
                listOf(
                    mock<ProductDetails.PricingPhase> {
                        on { billingPeriod } doReturn "P1M"
                        on { formattedPrice } doReturn "$99.90"
                        on { recurrenceMode } doReturn ProductDetails.RecurrenceMode.INFINITE_RECURRING
                    }.let { pricingPhase ->
                        mock<ProductDetails.PricingPhases> {
                            on { pricingPhaseList } doReturn listOf(pricingPhase)
                        }
                    }.let { pricingPhasesParam ->
                        mock<ProductDetails.SubscriptionOfferDetails> {
                            on { offerToken } doReturn "offer_monthly_details"
                            on { pricingPhases } doReturn pricingPhasesParam
                        }
                    }.let { subscriptionOfferDetailsParam ->
                        mock<ProductDetails> {
                            on { productId } doReturn "test_monthly"
                            on { subscriptionOfferDetails } doReturn listOf(subscriptionOfferDetailsParam)
                        }
                    },
                ),
                emptyList(),
            ).iterator()
            val acknowledgedPurchaseParamsList = mutableListOf<AcknowledgePurchaseParams>()
            val billingClient = object : FakeBillingClient() {
                override fun acknowledgePurchase(
                    p0: AcknowledgePurchaseParams,
                    p1: AcknowledgePurchaseResponseListener,
                ) {
                    acknowledgedPurchaseParamsList.add(p0)
                }

                override fun launchBillingFlow(p0: Activity, p1: BillingFlowParams): BillingResult {
                    val product = mock<Purchase.Product> {
                        on { productId } doReturn "test_monthly"
                        on { isAutoRenewing } doReturn true
                    }
                    purchasesUpdatedListener?.onPurchasesUpdated(
                        BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                        listOf(
                            mock<Purchase> {
                                on { productsList } doReturn listOf(product)
                                on { purchaseToken } doReturn "test_purchased"
                                on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                                on { purchaseTime } doReturn System.currentTimeMillis() - 49.hours.inWholeMilliseconds
                                on { isAcknowledged } doReturn false
                            },
                        )
                    )
                    return BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                }

                override fun queryProductDetailsAsync(
                    p0: QueryProductDetailsParams,
                    p1: ProductDetailsResponseListener,
                ) {
                    p1.onProductDetailsResponse(
                        BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                        QueryProductDetailsResult.create(
                            responseProductDetailsLists.next(),
                            emptyList(),
                        )
                    )
                }

                override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                }

                override fun startConnection(p0: BillingClientStateListener) {}
            }
            val billingClientBuilder = FakeBillingClientBuilder(billingClient)
            val billingImpl = BillingImpl(
                context,
                billingClientBuilder,
                products = persistentListOf(
                    BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
                ),
                productDetailsParamsBuilder = { FakeProductDetailsParamsBuilder() },
                billingFlowParamsBuilder = { FakeBillingFlowParamsBuilder() },
                resources = resources,
                log = FakeLog,
            )
            billingImpl.launchBillingFlow(mock(), "offer_monthly_details")
            assertEquals(
                BillingStatus.Purchased(
                    BillingProduct("test_monthly", BillingProduct.Type.SUBSCRIPTION),
                    expired = false,
                    refundable = false,
                    token = "test_purchased",
                ),
                billingImpl.status.value,
            )
            assertEquals(
                Message("Thanks for buying GeoShare Pro"),
                billingImpl.message.value,
            )
        }

    @Test
    fun launchBillingFlow_whenOfferTokenIsKnownAndPurchasesUpdatedResponseIsOkAndProductIsNotPurchased_setsStatusToNotPurchased() =
        runTest {
            val responseProductDetailsLists = listOf(
                listOf(
                    mock<ProductDetails.OneTimePurchaseOfferDetails> {
                        on { offerToken } doReturn "offer_lifetime_details"
                        on { formattedPrice } doReturn "$3.33"
                    }.let { oneTimePurchaseOfferDetailsParam ->
                        mock<ProductDetails> {
                            on { productId } doReturn "test_lifetime"
                            on { oneTimePurchaseOfferDetails } doReturn oneTimePurchaseOfferDetailsParam
                        }
                    },
                ),
                emptyList(),
            ).iterator()
            val acknowledgedPurchaseParamsList = mutableListOf<AcknowledgePurchaseParams>()
            val billingClient = object : FakeBillingClient() {
                override fun acknowledgePurchase(
                    p0: AcknowledgePurchaseParams,
                    p1: AcknowledgePurchaseResponseListener,
                ) {
                    acknowledgedPurchaseParamsList.add(p0)
                }

                override fun launchBillingFlow(p0: Activity, p1: BillingFlowParams): BillingResult {
                    val product = mock<Purchase.Product> {
                        on { productId } doReturn "spam"
                        on { isAutoRenewing } doReturn false
                    }
                    purchasesUpdatedListener?.onPurchasesUpdated(
                        BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                        listOf(
                            mock<Purchase> {
                                on { productsList } doReturn listOf(product)
                                on { purchaseToken } doReturn "test_purchased"
                                on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                                on { purchaseTime } doReturn System.currentTimeMillis()
                                on { isAcknowledged } doReturn false
                            },
                        )
                    )
                    return BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                }

                override fun queryProductDetailsAsync(
                    p0: QueryProductDetailsParams,
                    p1: ProductDetailsResponseListener,
                ) {
                    p1.onProductDetailsResponse(
                        BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                        QueryProductDetailsResult.create(
                            responseProductDetailsLists.next(),
                            emptyList(),
                        )
                    )
                }

                override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                }

                override fun startConnection(p0: BillingClientStateListener) {}
            }
            val billingClientBuilder = FakeBillingClientBuilder(billingClient)
            val billingImpl = BillingImpl(
                context,
                billingClientBuilder,
                products = persistentListOf(
                    BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
                ),
                productDetailsParamsBuilder = { FakeProductDetailsParamsBuilder() },
                billingFlowParamsBuilder = { FakeBillingFlowParamsBuilder() },
                resources = resources,
                log = FakeLog,
            )
            billingImpl.launchBillingFlow(mock(), "offer_lifetime_details")
            assertTrue(billingImpl.status.value is BillingStatus.NotPurchased)
            assertNull(billingImpl.message.value)
        }

    @Test
    fun showInAppMessages_waitsForConnection_andWhenResponseIsNoActionNeeded_doesNothing() = runTest {
        val purchaseTimeValue = System.currentTimeMillis()
        val purchasedProductIds = listOf(
            "spam_lifetime",
            "spam_monthly",
            "test_lifetime",
            "test_monthly",
        ).iterator()
        val billingClient = object : FakeBillingClient() {
            override fun showInAppMessages(
                p0: Activity,
                p1: InAppMessageParams,
                p2: InAppMessageResponseListener,
            ): BillingResult {
                p2.onInAppMessageResponse(
                    InAppMessageResult(
                        InAppMessageResult.InAppMessageResponseCode.NO_ACTION_NEEDED,
                        null,
                    )
                )
                return BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
            }

            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val product = mock<Purchase.Product> {
                    on { productId } doReturn purchasedProductIds.next()
                    on { isAutoRenewing } doReturn false
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
            ),
            resources = resources,
            log = FakeLog,
        )

        // Show in-app messages. It waits for connection, so status remains Loading
        val job = launch {
            billingImpl.showInAppMessages(mock())
        }
        assertTrue(billingImpl.status.value is BillingStatus.Loading)

        // Start connection. It queries product "spam", so status becomes NotPurchased
        billingImpl.startConnection()
        assertTrue(billingImpl.status.value is BillingStatus.NotPurchased)

        // Now that connection is ready, in-app messages run, but result is NO_ACTION_NEEDED, so status remains NotPurchased
        job.join()
        assertTrue(billingImpl.status.value is BillingStatus.NotPurchased)
    }

    @Test
    fun showInAppMessages_waitsForConnection_andWhenResponseIsSubscriptionStatusUpdated_setsNewStatus() = runTest {
        val purchaseTimeValue = System.currentTimeMillis()
        val purchasedProductIdsAndAutoRenewing = listOf(
            "spam_lifetime" to false,
            "spam_monthly" to true,
            "test_lifetime" to false,
            "test_monthly" to true,
        ).iterator()
        val billingClient = object : FakeBillingClient() {
            override fun showInAppMessages(
                p0: Activity,
                p1: InAppMessageParams,
                p2: InAppMessageResponseListener,
            ): BillingResult {
                p2.onInAppMessageResponse(
                    mock {
                        on { responseCode } doReturn InAppMessageResult.InAppMessageResponseCode.SUBSCRIPTION_STATUS_UPDATED
                    }
                )
                return BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
            }

            override fun queryPurchasesAsync(p0: QueryPurchasesParams, p1: PurchasesResponseListener) {
                val (productId, autoRenewing) = purchasedProductIdsAndAutoRenewing.next()
                val product = mock<Purchase.Product> {
                    on { this.productId } doReturn productId
                    on { isAutoRenewing } doReturn autoRenewing
                }
                p1.onQueryPurchasesResponse(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build(),
                    listOf(
                        mock<Purchase> {
                            on { productsList } doReturn listOf(product)
                            on { purchaseState } doReturn Purchase.PurchaseState.PURCHASED
                            on { purchaseTime } doReturn purchaseTimeValue
                            on { purchaseToken } doReturn "test_purchased"
                        },
                    )
                )
            }

            override fun startConnection(p0: BillingClientStateListener) {
                p0.onBillingSetupFinished(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.OK).build()
                )
            }
        }
        val billingClientBuilder = FakeBillingClientBuilder(billingClient)
        val billingImpl = BillingImpl(
            context,
            billingClientBuilder,
            products = persistentListOf(
                BillingProduct("test_lifetime", BillingProduct.Type.ONE_TIME),
            ),
            resources = resources,
            log = FakeLog,
        )

        // Show in-app messages. It waits for connection, so status remains Loading
        val job = launch {
            billingImpl.showInAppMessages(mock())
        }
        assertTrue(billingImpl.status.value is BillingStatus.Loading)

        // Start connection. It queries product "spam", so status becomes NotPurchased
        billingImpl.startConnection()
        assertTrue(billingImpl.status.value is BillingStatus.NotPurchased)

        // Now that connection is ready, in-app messages query product "test_lifetime", so status becomes Purchased
        job.join()
        assertEquals(
            BillingStatus.Purchased(
                product = billingImpl.products.first { it.id == "test_lifetime" },
                expired = false,
                refundable = true,
                token = "test_purchased",
            ),
            billingImpl.status.value,
        )
    }
}
