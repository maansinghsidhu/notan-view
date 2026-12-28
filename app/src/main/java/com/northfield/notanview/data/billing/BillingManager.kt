package com.northfield.notanview.data.billing

import android.app.Activity
import android.content.Context
import android.os.Build
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.northfield.notanview.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ProPlan(val productId: String, val productType: String) {
    MONTHLY("notanview_pro_monthly", BillingClient.ProductType.SUBS),
    YEARLY("notanview_pro_yearly", BillingClient.ProductType.SUBS),
    LIFETIME("notanview_pro_lifetime", BillingClient.ProductType.INAPP),
}

data class BillingUiState(
    val isPlayProActive: Boolean = false,
    val isDebugPreviewActive: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val isBillingAvailable: Boolean = false,
    val formattedPrices: Map<ProPlan, String> = emptyMap(),
    val statusMessage: String? = null,
) {
    val hasProAccess: Boolean
        get() = isPlayProActive || isDebugPreviewActive
}

class BillingManager(context: Context) : PurchasesUpdatedListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val mutableState = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = mutableState.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            scope.launch { refreshAll() }
            return
        }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    val ok = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                    mutableState.update { it.copy(isBillingAvailable = ok) }
                    if (ok) {
                        scope.launch { refreshAll() }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    mutableState.update { it.copy(isBillingAvailable = false) }
                }
            },
        )
    }

    fun onResumeReconcile() {
        if (billingClient.isReady) {
            scope.launch { reconcilePurchases() }
        } else {
            startConnection()
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        val effective = enabled && canUseOfflineProPreview()
        mutableState.update { it.copy(isDebugPreviewActive = effective) }
    }

    fun launchPurchase(activity: Activity, plan: ProPlan) {
        val details = productDetailsMap[plan.productId]
        if (!billingClient.isReady || details == null) {
            val offlineMsg = if (canUseOfflineProPreview()) {
                "Play Billing unavailable; use Test Pro Preview offline"
            } else {
                "Google Play Billing unavailable. Check Play Store connection and retry."
            }
            mutableState.update { it.copy(statusMessage = offlineMsg) }
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (plan.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                mutableState.update { it.copy(statusMessage = "No active subscription offer found") }
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    fun restorePurchases() {
        if (billingClient.isReady) {
            mutableState.update { it.copy(statusMessage = "Checking Google Play purchases…") }
            scope.launch { reconcilePurchases(showRestoreFeedback = true) }
        } else {
            mutableState.update {
                it.copy(statusMessage = "Google Play Billing unavailable offline. Retry when connected.")
            }
            startConnection()
        }
    }

    fun clearStatusMessage() {
        mutableState.update { it.copy(statusMessage = null) }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                scope.launch {
                    handlePurchases(purchases.orEmpty())
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                mutableState.update { it.copy(statusMessage = null) }
            }
            else -> {
                val msg = billingResult.debugMessage.ifBlank {
                    "Billing update status ${billingResult.responseCode}"
                }
                mutableState.update { it.copy(statusMessage = msg) }
            }
        }
    }

    private suspend fun refreshAll() {
        queryCatalog()
        reconcilePurchases()
    }

    private suspend fun queryCatalog() {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(ProPlan.MONTHLY.productId)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(ProPlan.YEARLY.productId)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                ),
            )
            .build()

        val inappParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(ProPlan.LIFETIME.productId)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                ),
            )
            .build()

        val prices = mutableMapOf<ProPlan, String>()
        val subsResult = billingClient.queryProductDetails(subsParams)
        subsResult.productDetailsList.orEmpty().forEach { details ->
            productDetailsMap[details.productId] = details
            val price = details.subscriptionOfferDetails?.firstOrNull()
                ?.pricingPhases?.pricingPhaseList?.lastOrNull()?.formattedPrice
            if (!price.isNullOrBlank()) {
                when (details.productId) {
                    ProPlan.MONTHLY.productId -> prices[ProPlan.MONTHLY] = price
                    ProPlan.YEARLY.productId -> prices[ProPlan.YEARLY] = price
                }
            }
        }

        val inappResult = billingClient.queryProductDetails(inappParams)
        inappResult.productDetailsList.orEmpty().forEach { details ->
            productDetailsMap[details.productId] = details
            val price = details.oneTimePurchaseOfferDetails?.formattedPrice
            if (!price.isNullOrBlank() && details.productId == ProPlan.LIFETIME.productId) {
                prices[ProPlan.LIFETIME] = price
            }
        }

        mutableState.update { it.copy(formattedPrices = prices) }
    }

    private suspend fun reconcilePurchases(showRestoreFeedback: Boolean = false) {
        val subsPurchases = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
        ).purchasesList

        val inappPurchases = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        ).purchasesList

        handlePurchases(subsPurchases + inappPurchases, showRestoreFeedback = showRestoreFeedback)
    }

    private suspend fun handlePurchases(
        purchases: List<Purchase>,
        showRestoreFeedback: Boolean = false,
    ) {
        val validIds = ProPlan.entries.map { it.productId }.toSet()
        var hasPurchased = false
        var hasPending = false

        for (purchase in purchases) {
            if (purchase.products.none { it in validIds }) continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    hasPurchased = true
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    hasPending = true
                }
            }
        }

        val restoreStatus = when {
            !showRestoreFeedback -> null
            hasPurchased -> "Pro Studio purchase restored"
            hasPending -> "Purchase pending confirmation"
            else -> "No active Google Play Pro purchases found"
        }

        mutableState.update { cur ->
            cur.copy(
                isPlayProActive = hasPurchased,
                isPendingPurchase = hasPending && !hasPurchased,
                statusMessage = restoreStatus ?: cur.statusMessage,
            )
        }
    }

    companion object {
        fun canUseOfflineProPreview(): Boolean = BuildConfig.DEBUG || isEmulatorRuntime()

        private fun isEmulatorRuntime(): Boolean {
            val fp = Build.FINGERPRINT.lowercase()
            val prod = Build.PRODUCT.lowercase()
            val hw = Build.HARDWARE.lowercase()
            val model = Build.MODEL.lowercase()
            return fp.startsWith("generic") ||
                fp.contains("emulator") ||
                prod.contains("sdk_gphone") ||
                prod.contains("emulator") ||
                hw.contains("ranchu") ||
                hw.contains("goldfish") ||
                model.contains("emulator") ||
                model.contains("android sdk built for")
        }
    }
}
