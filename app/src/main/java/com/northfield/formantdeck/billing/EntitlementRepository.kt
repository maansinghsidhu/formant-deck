package com.northfield.formantdeck.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.formantdeck.data.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTier {
    FREE,
    PRO,
}

enum class BillingPlanType(
    val productId: String,
    val productType: String,
    val fallbackTitle: String,
    val fallbackPrice: String,
    val isBestValue: Boolean = false,
) {
    MONTHLY(
        productId = "formantdeck_pro_monthly",
        productType = ProductType.SUBS,
        fallbackTitle = "Pro Monthly",
        fallbackPrice = "$4.99/mo",
    ),
    YEARLY(
        productId = "formantdeck_pro_yearly",
        productType = ProductType.SUBS,
        fallbackTitle = "Pro Annual",
        fallbackPrice = "$34.99/yr",
        isBestValue = true,
    ),
    LIFETIME(
        productId = "formantdeck_pro_lifetime",
        productType = ProductType.INAPP,
        fallbackTitle = "Pro Lifetime",
        fallbackPrice = "$54.99",
    ),
}

data class StoreProductOffer(
    val plan: BillingPlanType,
    val formattedPrice: String,
    val isPlayCatalogReady: Boolean,
)

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val hasLivePurchase: Boolean = false,
    val isDebugPreviewActive: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val isBillingConnected: Boolean = false,
    val statusMessage: String? = null,
    val offers: List<StoreProductOffer> = BillingPlanType.entries.map {
        StoreProductOffer(it, it.fallbackPrice, isPlayCatalogReady = false)
    },
)

interface EntitlementRepository {
    val state: StateFlow<EntitlementState>
    fun refreshPurchases()
    fun launchPurchase(activity: Activity, plan: BillingPlanType)
    fun restorePurchases()
    fun setDebugProPreview(enabled: Boolean)
    fun clearStatusMessage()
}

class PlayBillingEntitlementRepository(
    context: Context,
    private val preferencesRepository: PreferencesRepository,
    private val scope: CoroutineScope,
) : EntitlementRepository, PurchasesUpdatedListener {

    private val livePurchased = MutableStateFlow(false)
    private val pendingPurchase = MutableStateFlow(false)
    private val billingConnected = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)
    private val productDetailsMap = MutableStateFlow<Map<String, ProductDetails>>(emptyMap())

    override val state: StateFlow<EntitlementState> = combine(
        preferencesRepository.preferencesFlow,
        livePurchased,
        pendingPurchase,
        billingConnected,
        combine(statusMessage, productDetailsMap) { msg, details -> msg to details },
    ) { prefs, hasLive, isPending, connected, (msg, details) ->
        val preview = prefs.debugProPreviewEnabled
        val tier = if (hasLive || preview) AppTier.PRO else AppTier.FREE
        val offers = BillingPlanType.entries.map { plan ->
            val pd = details[plan.productId]
            val price = when (plan.productType) {
                ProductType.SUBS -> pd?.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
                    ?: plan.fallbackPrice
                else -> pd?.oneTimePurchaseOfferDetails?.formattedPrice ?: plan.fallbackPrice
            }
            StoreProductOffer(
                plan = plan,
                formattedPrice = price,
                isPlayCatalogReady = pd != null,
            )
        }
        EntitlementState(
            tier = tier,
            hasLivePurchase = hasLive,
            isDebugPreviewActive = preview,
            isPendingPurchase = isPending,
            isBillingConnected = connected,
            statusMessage = msg,
            offers = offers,
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = EntitlementState(),
    )

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    init {
        connectBillingClient()
    }

    private fun connectBillingClient() {
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        val ok = billingResult.responseCode == BillingResponseCode.OK
                        billingConnected.value = ok
                        if (ok) {
                            queryCatalog()
                            refreshPurchases()
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        billingConnected.value = false
                    }
                },
            )
        }
    }

    override fun refreshPurchases() {
        if (!billingClient.isReady) {
            connectBillingClient()
            return
        }
        queryActivePurchasesForType(ProductType.SUBS)
        queryActivePurchasesForType(ProductType.INAPP)
    }

    override fun restorePurchases() {
        statusMessage.value = "Checking Google Play purchase history..."
        refreshPurchases()
    }

    override fun setDebugProPreview(enabled: Boolean) {
        scope.launch {
            preferencesRepository.setDebugProPreviewEnabled(enabled)
            statusMessage.value = if (enabled) {
                "Test Pro Preview enabled for local evaluation."
            } else {
                "Switched back to Free tier."
            }
        }
    }

    override fun clearStatusMessage() {
        statusMessage.value = null
    }

    override fun launchPurchase(activity: Activity, plan: BillingPlanType) {
        val details = productDetailsMap.value[plan.productId]
        if (!billingClient.isReady || details == null) {
            statusMessage.value =
                "Google Play Billing catalog unavailable offline. Use Debug Pro Preview below to test Pro tools."
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (plan.productType == ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                statusMessage.value = "Subscription offer unavailable right now."
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingResponseCode.OK) {
            statusMessage.value = "Play Billing could not start (${result.debugMessage})."
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingResponseCode.OK -> handlePurchases(purchases.orEmpty())
            BillingResponseCode.USER_CANCELED -> {
                statusMessage.value = "Purchase canceled."
            }
            BillingResponseCode.ITEM_ALREADY_OWNED -> {
                refreshPurchases()
                statusMessage.value = "FormantDeck Pro is already owned — restored."
            }
            else -> {
                statusMessage.value = "Billing update: ${billingResult.debugMessage}"
            }
        }
    }

    private fun queryCatalog() {
        queryProductsForType(
            ProductType.SUBS,
            listOf(BillingPlanType.MONTHLY.productId, BillingPlanType.YEARLY.productId),
        )
        queryProductsForType(
            ProductType.INAPP,
            listOf(BillingPlanType.LIFETIME.productId),
        )
    }

    private fun queryProductsForType(productType: String, ids: List<String>) {
        val productList = ids.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            if (billingResult.responseCode == BillingResponseCode.OK) {
                val updated = productDetailsMap.value.toMutableMap()
                result.productDetailsList.forEach { pd ->
                    updated[pd.productId] = pd
                }
                productDetailsMap.value = updated
            }
        }
    }

    private fun queryActivePurchasesForType(productType: String) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(productType)
            .build()
        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingResponseCode.OK) {
                handlePurchases(purchases)
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        val validIds = BillingPlanType.entries.map { it.productId }.toSet()
        var foundPurchased = false
        var foundPending = false
        purchases.filter { it.products.any { pid -> pid in validIds } }.forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    foundPurchased = true
                    if (!purchase.isAcknowledged) {
                        acknowledge(purchase)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    foundPending = true
                }
            }
        }
        if (foundPurchased) {
            livePurchased.value = true
            pendingPurchase.value = false
            statusMessage.value = "FormantDeck Pro active."
        } else if (foundPending) {
            pendingPurchase.value = true
            statusMessage.value = "Purchase pending Play confirmation."
        }
    }

    private fun acknowledge(purchase: Purchase) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        scope.launch(Dispatchers.IO) {
            billingClient.acknowledgePurchase(params) { /* Acknowledged asynchronously */ }
        }
    }
}
