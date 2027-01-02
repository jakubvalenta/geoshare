package page.ooooo.geoshare.data.billing

import com.android.billingclient.api.Purchase
import com.android.billingclient.api.Purchase.PurchaseState
import kotlin.time.Duration

/**
 * Finds a [Purchase] that contains one of known [products] and returns a [BillingStatus] based on it. If no [Purchase]
 * with a known product is found, it returns [BillingStatus.NotPurchased].
 */
fun List<Purchase>.getBillingStatus(products: List<BillingProduct>, refundableDuration: Duration): BillingStatus {
    for (purchase in this) {
        when (purchase.purchaseState) {
            PurchaseState.PURCHASED -> {
                val knownProduct = purchase.productsList.getKnownProduct(products)
                if (knownProduct != null) {
                    return BillingStatus.Purchased(
                        product = knownProduct.product,
                        expired = knownProduct.product.type == BillingProduct.Type.SUBSCRIPTION && knownProduct.purchaseProduct.isAutoRenewing != true,
                        refundable = purchase.purchaseTime > System.currentTimeMillis() - refundableDuration.inWholeMilliseconds,
                        token = purchase.purchaseToken,
                    )
                }
            }

            PurchaseState.PENDING -> {
                return BillingStatus.Pending
            }
        }
    }
    return BillingStatus.NotPurchased
}

private data class KnownProduct(val product: BillingProduct, val purchaseProduct: Purchase.Product)

private fun List<Purchase.Product>.getKnownProduct(products: List<BillingProduct>): KnownProduct? {
    for (purchaseProduct in this) {
        val product = products.firstOrNull { product -> product.id == purchaseProduct.productId }
        if (product != null) {
            return KnownProduct(product, purchaseProduct)
        }
    }
    return null
}
