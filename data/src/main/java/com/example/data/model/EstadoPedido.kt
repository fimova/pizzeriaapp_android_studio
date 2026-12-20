package com.example.pizzeriaapp.model

enum class EstadoPedido(val etiqueta: String) {
    EN_PREPARACION("En preparación"),
    LISTO("Listo"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado");

    // flujo habitual para pedidos a domicilio
    fun siguiente(): EstadoPedido? = when (this) {
        EN_PREPARACION -> LISTO
        LISTO -> EN_CAMINO
        EN_CAMINO -> ENTREGADO
        ENTREGADO -> null
    }

    // flujo específico según la preferencia de entrega
    fun siguiente(
        preferenciaEntrega: PreferenciaEntrega
    ): EstadoPedido? {
        return when (preferenciaEntrega) {
            PreferenciaEntrega.DOMICILIO -> siguiente()

            PreferenciaEntrega.RETIRO_EN_LOCAL -> when (this) {
                EN_PREPARACION -> LISTO
                LISTO -> ENTREGADO
                EN_CAMINO, ENTREGADO -> null
            }
        }
    }
}