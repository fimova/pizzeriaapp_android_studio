# ProviderClient: prueba del Content Provider

Aplicación Android auxiliar para comprobar que otra aplicación puede consultar
los pedidos publicados por el Content Provider de PizzeriaApp.

## URI consultada

content://com.example.pizzeriaapp.provider/pedidos

## Permiso requerido

com.example.pizzeriaapp.permission.READ_PEDIDOS

La app cliente declara este permiso en su AndroidManifest.xml.

## Cómo reproducir la prueba

1. Instalar y abrir PizzeriaApp en un dispositivo o emulador Android
2. Registrar al menos un pedido
3. Dejar PizzeriaApp en segundo plano (no forzar su cierre)
4. Instalar y abrir ProviderClient en el mismo dispositivo
5. Pulsar “Consultar pedidos”. La pantalla debe mostrar los pedidos devueltos
   por el Content Provider
6. Registrar otro pedido en PizzeriaApp, volver a ProviderClient y pulsar de
   nuevo “Consultar pedidos”. El nuevo pedido debe aparecer en el resultado

## Alcance

Los pedidos se almacenan en memoria. Si Android termina el proceso de
PizzeriaApp, los datos de prueba pueden dejar de estar disponibles.
Esta prueba no usa un backend.