package com.example.myapplication.repository

import com.example.myapplication.data.QrResult
import com.example.myapplication.data.repository.QrRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class QrRepositoryTest : StringSpec({
    "processQrContent envuelve el contenido leído" {
        QrRepository().processQrContent("https://ejemplo.cl") shouldBe QrResult("https://ejemplo.cl")
    }
})
