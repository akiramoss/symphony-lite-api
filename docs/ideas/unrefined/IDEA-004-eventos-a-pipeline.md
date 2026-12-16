# IDEA-004 — Publicar las interacciones para analytics fuera de la API

## Idea
Publicar cada interacción con un patrón outbox (tabla de salida en la misma transacción y un proceso que la envía a una cola) para alimentar un pipeline de analytics separado de la base de datos de la API.

## Preguntas abiertas
- ¿Qué cola o servicio (Kafka, SQS, otro)?
- ¿Qué métricas necesita el producto que la API no pueda calcular en JPQL?
