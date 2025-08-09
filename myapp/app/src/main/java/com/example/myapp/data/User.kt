package com.example.myapp.data

import com.google.firebase.firestore.PropertyName

data class User(
    @get:PropertyName("uid") @JvmField
    val uid: String = "",

    @get:PropertyName("name") @JvmField
    val name: String = "",

    @get:PropertyName("email") @JvmField
    val email: String = ""
    // ເຮົາຈະເພີ່ມ field ອື່ນໆ (ເບີໂທ, ທີ່ຢູ່) ໃນໄລຍະທີ 2
) {
    // ເພີ່ມ Constructor ທີ່ບໍ່ມີ parameter
    constructor() : this("", "", "")
}
