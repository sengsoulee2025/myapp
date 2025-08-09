// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // ປະກາດ plugin ຕ່າງໆທີ່ໂປຣເຈັກຈະໃຊ້, ພ້ອມເວີຊັນ
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false
    alias(libs.plugins.google.gms.google.services) apply false
}
