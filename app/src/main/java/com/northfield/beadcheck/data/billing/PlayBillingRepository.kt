package com.northfield.beadcheck.data.billing

import android.app.Activity
import android.content.Context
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object BeadCheckSkus {
    const val PRO_MONTHLY = "beadcheck_pro_monthly"
    const val PRO_YEARLY = "beadcheck_pro_yearly"
    const val PRO_LIFETIME = "beadcheck_pro_lifetime"
}

data class BillingUiState(
    val isPlayProActive: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val isBillingAvailable: Boolean = false,
    val monthlyPrice: String = "$4.99",
    val yearlyPrice: String = "$29.99",
    val lifetimePrice: String = "$59.99",
    val statusMessage: String? = null,
)

class PlayBillingRepository(context: Context) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    private val state = MutableStateFlow(BillingUiState())
    val billingState: StateFlow<BillingUiState> = state.asStateFlow()

    private var billingClient: BillingClient? = null

    fun start() {
        if (billingClient != null) {
            refreshPurchases()
            return
        }
        runCatching {
            val client = BillingClient.newBuilder(appContext)
                .setListener(this)
                .enableAutoServiceReconnection()
                .enablePendingPurchases(
                    PendingPurchasesParams.newBuilder()
                        .enableOneTimeProducts()
                        .enablePrepaidPlans()
                        .build(),
                )
                .build()
            billingClient = client
            connect(client)
        }.onFailure {
            state.value = state.value.copy(isBillingAvailable = false)
        }
    }

    private fun connect(client: BillingClient) {
        client.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        state.value = state.value.copy(isBillingAvailable = true)
                        queryCatalog()
                        refreshPurchases()
                    } else {
                        state.value = state.value.copy(isBillingAvailable = false)
                    }
                }

                override fun onBillingServiceDisconnected() {
                    state.value = state.value.copy(isBillingAvailable = false)
                }
            },
        )
    }

    fun refreshPurchases() {
        val client = billingClient ?: return
        if (!client.isReady) {
            connect(client)
            return
        }
        var activeFound = false
        var pendingFound = false

        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        client.queryPurchasesAsync(subsParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val eval = evaluatePurchases(client, purchases)
                activeFound = activeFound || eval.first
                pendingFound = pendingFound || eval.second
                state.value = state.value.copy(
                    isPlayProActive = activeFound,
                    isPendingPurchase = pendingFound,
                )
            }
        }

        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        client.queryPurchasesAsync(inAppParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val eval = evaluatePurchases(client, purchases)
                activeFound = activeFound || eval.first
                pendingFound = pendingFound || eval.second
                state.value = state.value.copy(
                    isPlayProActive = activeFound,
                    isPendingPurchase = pendingFound,
                )
            }
        }
    }

    fun launchPurchase(activity: Activity, productId: String): Boolean {
        val client = billingClient
        val details = productDetailsMap[productId]
        if (client == null || !client.isReady || details == null) {
            state.value = state.value.copy(
                statusMessage = "Play Store unavailable offline",
            )
            return false
        }

        val paramsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                paramsBuilder.setOfferToken(offerToken)
            }
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(paramsBuilder.build()))
            .build()
        val result = client.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val client = billingClient
                if (client != null && purchases != null) {
                    val eval = evaluatePurchases(client, purchases)
                    state.value = state.value.copy(
                        isPlayProActive = eval.first || state.value.isPlayProActive,
                        isPendingPurchase = eval.second,
                        statusMessage = null,
                    )
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                state.value = state.value.copy(statusMessage = null)
            }
            else -> {
                state.value = state.value.copy(
                    statusMessage = result.debugMessage.takeIf { it.isNotBlank() },
                )
            }
        }
    }

    private fun queryCatalog() {
        val client = billingClient ?: return
        val subsList = listOf(BeadCheckSkus.PRO_MONTHLY, BeadCheckSkus.PRO_YEARLY).map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        client.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(subsList).build(),
        ) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.forEach { pd ->
                    productDetailsMap[pd.productId] = pd
                }
                val monthly = detailsResult.productDetailsList
                    .firstOrNull { it.productId == BeadCheckSkus.PRO_MONTHLY }
                    ?.subscriptionOfferDetails?.firstOrNull()
                    ?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice
                val yearly = detailsResult.productDetailsList
                    .firstOrNull { it.productId == BeadCheckSkus.PRO_YEARLY }
                    ?.subscriptionOfferDetails?.firstOrNull()
                    ?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice
                state.value = state.value.copy(
                    monthlyPrice = monthly ?: state.value.monthlyPrice,
                    yearlyPrice = yearly ?: state.value.yearlyPrice,
                )
            }
        }

        val inAppList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BeadCheckSkus.PRO_LIFETIME)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        )
        client.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(inAppList).build(),
        ) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.forEach { pd ->
                    productDetailsMap[pd.productId] = pd
                }
                val lifetime = detailsResult.productDetailsList
                    .firstOrNull { it.productId == BeadCheckSkus.PRO_LIFETIME }
                    ?.oneTimePurchaseOfferDetails?.formattedPrice
                state.value = state.value.copy(
                    lifetimePrice = lifetime ?: state.value.lifetimePrice,
                )
            }
        }
    }

    private fun evaluatePurchases(
        client: BillingClient,
        purchases: List<Purchase>,
    ): Pair<Boolean, Boolean> {
        var active = false
        var pending = false
        val validSkus = setOf(
            BeadCheckSkus.PRO_MONTHLY,
            BeadCheckSkus.PRO_YEARLY,
            BeadCheckSkus.PRO_LIFETIME,
        )
        purchases.filter { p -> p.products.any { it in validSkus } }.forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    active = true
                    if (!purchase.isAcknowledged) {
                        val ack = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        client.acknowledgePurchase(ack) { }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
            }
        }
        return active to pending
    }

    fun endConnection() {
        billingClient?.endConnection()
        billingClient = null
    }
}
