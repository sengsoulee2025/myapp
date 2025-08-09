package com.example.myapp.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

// ໃຊ້ @JvmField ເພື່ອໃຫ້ Firestore ເຂົ້າເຖິງຕົວແປໄດ້ໂດຍກົງ
data class Transaction(
    @DocumentId
    val id: String = "",

    @get:PropertyName("userId") @JvmField
    val userId: String = "",

    @get:PropertyName("amount") @JvmField
    val amount: Double = 0.0,

    @get:PropertyName("type") @JvmField
    val type: String = "",

    @get:PropertyName("description") @JvmField
    val description: String = "",

    @get:PropertyName("category") @JvmField
    val category: String = "",

    @ServerTimestamp
    @get:PropertyName("date") @JvmField
    val date: Date? = null
) {
    // ເພີ່ມ Constructor ທີ່ບໍ່ມີ parameter, ເປັນສິ່ງທີ່ Firestore ຕ້ອງການ
    constructor() : this("", "", 0.0, "", "", "", null)
}
