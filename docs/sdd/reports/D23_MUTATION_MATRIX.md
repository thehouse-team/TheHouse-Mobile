# D23 — Matriz de mutaciones reactivas

| Operación | Emisor | Recurso invalidado | Consumidor | Protección de sesión | Prueba | Resultado |
|---|---|---|---|---|---|---|
| Upload foto edificio | BuildingDetailViewModel | BUILDING, PUBLICATION | LandlordDashboard | sessionEpoch | MutationSyncBusTest | Implementado |
| Remove foto edificio | BuildingDetailViewModel | BUILDING, PUBLICATION | LandlordDashboard | sessionEpoch | MutationSyncBusTest | Implementado |
| Pause/resume cuarto | BuildingDetailViewModel | ROOM, PUBLICATION | LandlordDashboard | sessionEpoch | MutationSyncBusTest | Implementado |
| Publicar edificio | BuildingDetailViewModel | BUILDING, PUBLICATION | LandlordDashboard | sessionEpoch | MutationSyncBusTest | Implementado |
| Mutaciones landlord dashboard | LandlordDashboardViewModel | (consumer) | - | sessionEpoch + dedup | MutationSyncBusTest | Implementado |
| Bus core | MutationSyncBus | todos | todos | sessionEpoch + versiones | MutationSyncBusTest | Implementado |