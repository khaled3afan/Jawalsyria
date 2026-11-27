package com.syriamobile.app

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.telephony.SmsManager
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: ServiceAdapter
    private var pendingItem: ServiceItem? = null
    private val allCategories = ServiceRepository.getAllCategories()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // سواء وافق المستخدم أو رفض، نعيد محاولة تنفيذ آخر خدمة ضغط عليها
        pendingItem?.let { runAction(it) }
        pendingItem = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ServiceAdapter { item -> onServiceClicked(item) }
        recyclerView.adapter = adapter
        adapter.submit(allCategories)

        val searchBox = findViewById<TextInputEditText>(R.id.searchBox)
        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterList(s?.toString().orEmpty())
            }
        })
    }

    private fun filterList(query: String) {
        if (query.isBlank()) {
            adapter.submit(allCategories)
            return
        }
        val q = query.trim()
        val filtered = allCategories.mapNotNull { category ->
            val matchingItems = category.items.filter { item ->
                item.title.contains(q, ignoreCase = true) ||
                    item.subtitle.contains(q, ignoreCase = true) ||
                    (item.ussdCode?.contains(q) == true) ||
                    category.company.contains(q, ignoreCase = true)
            }
            if (matchingItems.isEmpty()) null else category.copy(items = matchingItems)
        }
        adapter.submit(filtered)
    }

    private fun onServiceClicked(item: ServiceItem) {
        val neededPermission = when (item.type) {
            ActionType.USSD -> Manifest.permission.CALL_PHONE
            ActionType.SMS -> Manifest.permission.SEND_SMS
        }
        if (ContextCompat.checkSelfPermission(this, neededPermission) != PackageManager.PERMISSION_GRANTED) {
            pendingItem = item
            permissionLauncher.launch(arrayOf(neededPermission))
        } else {
            runAction(item)
        }
    }

    private fun runAction(item: ServiceItem) {
        when (item.type) {
            ActionType.USSD -> dialUssd(item)
            ActionType.SMS -> sendSms(item)
        }
    }

    private fun dialUssd(item: ServiceItem) {
        val code = item.ussdCode ?: return
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(this, "صلاحية الاتصال مطلوبة لتنفيذ هذا الكود", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_CALL)
            intent.data = Uri.parse("tel:" + Uri.encode(code))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "تعذر تنفيذ الكود: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendSms(item: ServiceItem) {
        val number = item.smsNumber ?: return
        val body = item.smsBody ?: ""
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(this, "صلاحية الرسائل مطلوبة لتنفيذ هذا الكود", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(number, null, body, null, null)
            Toast.makeText(this, "تم إرسال الرسالة إلى $number", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "تعذر إرسال الرسالة: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
