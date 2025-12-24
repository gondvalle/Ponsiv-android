package com.ponsiv.core.model

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Order(
    val id: @Serializable(with = UUIDSerializer::class) UUID = UUID.randomUUID(),
    var productID: String,
    var brand: String,
    var title: String,
    var size: String,
    var status: Status = Status.Processing,
    @Serializable(with = InstantSerializer::class)
    var createdAt: Instant = Clock.System.now()
)

@Serializable
enum class Status(val label: String) {
    Processing("Procesando"),
    Shipped("En reparto"),
    Delivered("Entregado")
}

val Order.localizedDate: String
    get() = FormatterUtils.formatOrderDate(createdAt)
