package com.example.hamsterpos.ui.screen.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hamsterpos.data.model.ShopInfo
import com.example.hamsterpos.domain.repository.ShopRepository
import kotlinx.coroutines.launch

class SetupViewModel(private val shopRepository: ShopRepository) : ViewModel() {

    private var isSaving = false

    // เรียก onSaved หลังบันทึกเสร็จแล้วเท่านั้น
    fun saveShopInfo(shopName: String, promptPayId: String, onSaved: () -> Unit) {
        if (isSaving) return
        isSaving = true
        // ทำงานใน background thread เพื่อไม่ให้กระทบกับ UI
        viewModelScope.launch {
            val shopInfo = ShopInfo(shopName = shopName, promptPayId = promptPayId)
            shopRepository.insertOrUpdate(shopInfo)
            onSaved()
        }
    }
}
