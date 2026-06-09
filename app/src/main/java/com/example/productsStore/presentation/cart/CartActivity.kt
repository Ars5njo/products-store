package com.example.productsstore.presentation.cart

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.productsstore.R
import com.example.productsstore.di.AppGraph
import com.example.productsstore.domain.model.CartItem
import com.example.productsstore.presentation.common.bold
import com.example.productsstore.presentation.common.createOfflineBanner
import com.example.productsstore.presentation.common.dp
import com.example.productsstore.presentation.common.OfflineBannerController
import com.example.productsstore.presentation.common.show
import com.example.productsstore.presentation.detail.ProductDetailActivity
import com.example.productsstore.reminders.PurchaseReminderScheduler
import com.example.productsstore.reminders.PurchaseReminderStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CartActivity : AppCompatActivity() {
    private val cartRepository by lazy { AppGraph.cartRepository(applicationContext) }

    private lateinit var adapter: CartAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyText: TextView
    private lateinit var reminderCheckBox: CheckBox
    private lateinit var clearButton: Button
    private lateinit var offlineBannerController: OfflineBannerController

    private var state = CartState()
    private var enableReminderAfterPermission = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(createContentView())
    }

    override fun onStart() {
        super.onStart()
        offlineBannerController.start()
    }

    override fun onStop() {
        offlineBannerController.stop()
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        dispatch(CartIntent.ScreenShown)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != REQUEST_POST_NOTIFICATIONS) return

        val granted = grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
        if (granted && enableReminderAfterPermission) {
            dispatch(CartIntent.ReminderCheckedChanged(true))
        } else {
            renderState()
            Toast.makeText(
                this,
                "Без разрешения на уведомления напоминания не включатся",
                Toast.LENGTH_SHORT,
            ).show()
        }
        enableReminderAfterPermission = false
    }

    private fun createContentView(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
        }

        val toolbar = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(8), dp(12), dp(16), dp(8))
        }

        val backButton = ImageButton(this).apply {
            setImageResource(R.drawable.ic_arrow_back_24)
            contentDescription = "Назад"
            background = null
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setOnClickListener { dispatch(CartIntent.BackClicked) }
        }

        val toolbarTitle = TextView(this).apply {
            text = "Корзина"
            textSize = 22f
            bold()
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f,
            )
        }

        toolbar.addView(backButton)
        toolbar.addView(toolbarTitle)

        val offlineBanner = createOfflineBanner()
        offlineBannerController = OfflineBannerController(this, offlineBanner)

        adapter = CartAdapter { item ->
            dispatch(CartIntent.ItemClicked(item.productId))
        }

        recyclerView = RecyclerView(this).apply {
            id = R.id.cart_list
            layoutManager = LinearLayoutManager(this@CartActivity)
            adapter = this@CartActivity.adapter
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f,
            )
        }

        emptyText = TextView(this).apply {
            id = R.id.cart_empty_text
            text = "Корзина пуста"
            gravity = Gravity.CENTER
            textSize = 16f
            alpha = 0.72f
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f,
            )
        }

        reminderCheckBox = CheckBox(this).apply {
            id = R.id.cart_purchase_reminder_checkbox
            text = "Напоминать о покупке"
            textSize = 16f
            minHeight = dp(48)
            setPadding(dp(16), dp(4), dp(16), dp(4))
            setOnClickListener {
                val checked = isChecked
                if (checked && !hasNotificationPermission()) {
                    isChecked = false
                    requestNotificationPermissionForReminders()
                } else {
                    dispatch(CartIntent.ReminderCheckedChanged(checked))
                }
            }
        }

        clearButton = Button(this).apply {
            id = R.id.cart_clear_button
            text = "Очистить корзину"
            isAllCaps = false
            setOnClickListener { dispatch(CartIntent.ClearClicked) }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply {
                setMargins(dp(16), dp(8), dp(16), dp(16))
            }
        }

        root.addView(toolbar)
        root.addView(offlineBanner)
        root.addView(recyclerView)
        root.addView(emptyText)
        root.addView(reminderCheckBox)
        root.addView(clearButton)
        renderState()
        return root
    }

    private fun dispatch(intent: CartIntent) {
        val result = CartUpdate.update(state, intent)
        state = result.state
        renderState()
        result.effects.forEach(::handleEffect)
    }

    private fun handleEffect(effect: CartEffect) {
        when (effect) {
            CartEffect.LoadCart -> loadCart()
            CartEffect.ClearCart -> clearCart()
            is CartEffect.EnablePurchaseReminders -> enablePurchaseReminders(effect.items)
            CartEffect.DisablePurchaseReminders -> disablePurchaseReminders()
            is CartEffect.NavigateToDetails -> {
                startActivity(
                    Intent(this, ProductDetailActivity::class.java)
                        .putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, effect.productId),
                )
            }
            CartEffect.Finish -> finish()
        }
    }

    private fun loadCart() {
        lifecycleScope.launch {
            val loadedItems = withContext(Dispatchers.IO) {
                cartRepository.getItems()
            }
            val isReminderEnabled = withContext(Dispatchers.IO) {
                val store = PurchaseReminderStore(this@CartActivity)
                val enabled = store.isEnabled() && loadedItems.isNotEmpty()
                if (enabled) {
                    PurchaseReminderScheduler.syncActiveReminders(this@CartActivity, loadedItems)
                } else if (loadedItems.isEmpty()) {
                    PurchaseReminderScheduler.disable(this@CartActivity)
                }
                enabled
            }
            dispatch(CartIntent.CartLoaded(loadedItems, isReminderEnabled))
        }
    }

    private fun clearCart() {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                cartRepository.clear()
                PurchaseReminderScheduler.disable(this@CartActivity)
            }
            dispatch(CartIntent.CartCleared)
        }
    }

    private fun enablePurchaseReminders(items: List<CartItem>) {
        PurchaseReminderScheduler.enable(this, items)
        Toast.makeText(this, "Напоминания включены", Toast.LENGTH_SHORT).show()
    }

    private fun disablePurchaseReminders() {
        PurchaseReminderScheduler.disable(this)
        Toast.makeText(this, "Напоминания выключены", Toast.LENGTH_SHORT).show()
    }

    private fun renderState() {
        adapter.submitItems(state.items)
        recyclerView.show(state.hasItems)
        emptyText.show(!state.hasItems)
        reminderCheckBox.show(state.hasItems)
        reminderCheckBox.isEnabled = state.hasItems && !state.isLoading
        reminderCheckBox.isChecked = state.isReminderEnabled
        clearButton.show(state.hasItems)
        clearButton.isEnabled = state.hasItems && !state.isLoading
    }

    private fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestNotificationPermissionForReminders() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            dispatch(CartIntent.ReminderCheckedChanged(true))
            return
        }

        enableReminderAfterPermission = true
        requestPermissions(
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            REQUEST_POST_NOTIFICATIONS,
        )
    }

    companion object {
        private const val REQUEST_POST_NOTIFICATIONS = 1001
    }
}
