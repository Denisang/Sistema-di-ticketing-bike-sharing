# Sistema di Ticketing Bike Sharing - Comune di Repetita Juvant

Sistema di gestione segnalazioni e manutenzione per un servizio di bike sharing comunale con 100 biciclette, 10 stazioni e 5 tecnici manutentori.

## 📋 Caratteristiche Principali

- **Gestione Segnalazioni**: Raccogli segnalazioni da utenti (freni usurati, gomme sgonfie, luci non funzionanti)
- **Assegnazione Automatica Ottimizzata**: Distribuisci i ticket ai tecnici minimizzando il personale impiegato
- **Limite Giornaliero**: Max 8 interventi per tecnico al giorno
- **Aggiornamento Stato**: I tecnici possono aggiornare lo stato delle riparazioni
- **Statistiche Mensili**: Report completi con metriche e analisi
- **Gestione Completa**: Bici, stazioni e tecnici

## 🛠️ Tecnologie Utilizzate

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (in-memory)
- **Lombok**
- **Maven**

## 📦 Prerequisiti

- **Java JDK 17** o superiore
- **Maven 3.6+**
- **Postman** (per testare le API)

## 🚀 Installazione e Avvio

### 1. Compila il progetto

```bash
cd bike-sharing-ticketing
mvn clean install
```

### 2. Avvia l'applicazione

```bash
mvn spring-boot:run
```

L'applicazione sarà disponibile su: **http://localhost:8080**

### 3. Verifica l'avvio

Al avvio vedrai:

```
==============================================
Bike Sharing Ticketing System - AVVIATO
==============================================
API disponibili su: http://localhost:8080/api
H2 Console: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:bikesharing
Username: sa
Password: (vuota)
==============================================

✓ Creato 10 stazioni
✓ Creato 5 tecnici
✓ Creato 100 biciclette
Inizializzazione completata!
```

## 📊 Dati Iniziali

L'applicazione inizializza automaticamente:

### 10 Stazioni
- Piazza Duomo
- Stazione Centrale
- Parco Sempione
- Navigli
- Porta Venezia
- Citylife
- Isola
- Brera
- Corso Buenos Aires
- Porta Romana

### 100 Biciclette
- Codici: BIKE001 - BIKE100
- Distribuite tra le 10 stazioni
- Tutte disponibili all'avvio

### 5 Tecnici
1. Mario Rossi (TECH001)
2. Luigi Bianchi (TECH002)
3. Giuseppe Verdi (TECH003)
4. Anna Ferrari (TECH004)
5. Maria Romano (TECH005)

Ogni tecnico può gestire max **8 interventi al giorno**.

## 🔧 API Endpoints

### Ticket Management

| Metodo | Endpoint | Descrizione |
|--------|----------|-------------|
| POST | `/api/tickets` | Crea nuova segnalazione |
| GET | `/api/tickets` | Lista tutti i ticket |
| GET | `/api/tickets/{id}` | Dettagli ticket specifico |
| GET | `/api/tickets/status/{status}` | Filtra per stato (OPEN, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED) |
| GET | `/api/tickets/open-priority` | Ticket aperti ordinati per priorità |
| PUT | `/api/tickets/{id}/status` | Aggiorna stato ticket |
| POST | `/api/tickets/assign-technicians` | **Assegnazione automatica ottimizzata** |
| GET | `/api/tickets/statistics/{year}/{month}` | Statistiche mensili |

### Bikes

| Metodo | Endpoint | Descrizione |
|--------|----------|-------------|
| GET | `/api/bikes` | Tutte le bici |
| GET | `/api/bikes/{id}` | Bici per ID |
| GET | `/api/bikes/code/{code}` | Bici per codice (es: BIKE001) |
| GET | `/api/bikes/available` | Bici disponibili |
| GET | `/api/bikes/in-maintenance` | Bici in manutenzione |

### Stations

| Metodo | Endpoint | Descrizione |
|--------|----------|-------------|
| GET | `/api/stations` | Tutte le stazioni |
| GET | `/api/stations/{id}` | Stazione per ID |
| GET | `/api/stations/active` | Stazioni attive |

### Technicians

| Metodo | Endpoint | Descrizione |
|--------|----------|-------------|
| GET | `/api/technicians` | Tutti i tecnici |
| GET | `/api/technicians/{id}` | Tecnico per ID |
| GET | `/api/technicians/active` | Tecnici attivi |

## 📮 Testing con Postman

### 1. Importa la Collection

1. Apri Postman
2. Click su **Import**
3. Seleziona il file: `Bike_Sharing_Ticketing.postman_collection.json`
4. La collection sarà pronta all'uso

### 2. Struttura della Collection

La collection è organizzata in 8 sezioni:

1. **Setup - Visualizza Dati Iniziali**: Verifica stazioni, bici e tecnici
2. **Gestione Ticket - Creazione Segnalazioni**: Crea diversi tipi di ticket
3. **Visualizzazione Ticket**: Query e filtri
4. **Assegnazione Automatica Tecnici**: Sistema ottimizzato
5. **Aggiornamento Stato da Tecnici**: Workflow riparazione
6. **Statistiche Mensili**: Report analitici
7. **Gestione Bici**: Query su bici disponibili/in manutenzione
8. **Test Completo Workflow**: Scenario end-to-end

### 3. Workflow di Test Raccomandato

#### Passo 1: Verifica Setup Iniziale
```
GET /api/stations
GET /api/bikes
GET /api/technicians
```

#### Passo 2: Crea Segnalazioni
```
POST /api/tickets
Body esempio:
{
  "bikeId": 1,
  "issueType": "BRAKES_WORN",
  "description": "I freni anteriori sono usurati",
  "reportedBy": "Marco Pellegrini",
  "priority": 3
}
```

**Tipi di problema disponibili**:
- `BRAKES_WORN` - Freni usurati
- `FLAT_TIRE` - Gomme sgonfie
- `LIGHTS_NOT_WORKING` - Luci non funzionanti
- `CHAIN_PROBLEM` - Problema catena
- `SEAT_DAMAGED` - Sella danneggiata
- `OTHER` - Altro

**Priorità**:
- `1` - Bassa
- `2` - Media
- `3` - Alta

#### Passo 3: Visualizza Ticket Aperti
```
GET /api/tickets/open-priority
```
Mostra ticket ordinati per priorità (alta → bassa) e data

#### Passo 4: Assegnazione Automatica
```
POST /api/tickets/assign-technicians
```

**Algoritmo di Ottimizzazione**:
- Ordina ticket per priorità decrescente
- Assegna al tecnico con meno carico di lavoro
- Rispetta limite di 8 interventi/giorno
- Usa solo tecnici necessari (minimizza costi)

**Risposta esempio**:
```json
{
  "techniciansUsed": 2,
  "totalTicketsAssigned": 12,
  "assignmentsByTechnician": {
    "Mario Rossi": 8,
    "Luigi Bianchi": 4
  },
  "messages": [
    "Assegnati 12 ticket utilizzando 2 tecnico/i"
  ]
}
```

#### Passo 5: Tecnici Aggiornano Stato
```
PUT /api/tickets/1/status
Body:
{
  "status": "IN_PROGRESS",
  "technicianNotes": "Iniziata riparazione freni"
}
```

**Stati possibili**:
- `OPEN` - Aperto
- `ASSIGNED` - Assegnato
- `IN_PROGRESS` - In lavorazione
- `COMPLETED` - Completato (bici torna disponibile)
- `CANCELLED` - Annullato

#### Passo 6: Completa Riparazione
```
PUT /api/tickets/1/status
Body:
{
  "status": "COMPLETED",
  "technicianNotes": "Sostituiti dischi e pastiglie. Bici operativa."
}
```

**Effetti**:
- Ticket passa a COMPLETED
- Bici esce dalla manutenzione
- Bici diventa disponibile
- Aggiornata data ultima manutenzione

#### Passo 7: Statistiche Mensili
```
GET /api/tickets/statistics/2026/3
```

**Metriche incluse**:
- Totale ticket
- Ticket per stato
- Ticket per tipo problema
- Ticket per tecnico
- Tempo medio risoluzione (ore)
- Bici in manutenzione
- Problema più comune
- Tecnico più attivo

## 🎯 Requisiti Soddisfatti

### ✅ Raccolta Segnalazioni
- Endpoint POST per creare ticket
- Tipi: freni usurati, gomme sgonfie, luci non funzionanti (+ altro)
- Priorità configurabile

### ✅ Gestione Tecnici
- 5 tecnici configurati
- Max 8 interventi/giorno rispettato
- Sistema verifica carico prima di assegnare

### ✅ Ottimizzazione Costi
- Algoritmo usa minimo numero di tecnici
- Esempio: 12 ticket → usa 2 tecnici invece di 5
- Bilanciamento automatico del carico

### ✅ Aggiornamento Stato
- Tecnici possono aggiornare stato
- Note tecnico salvate
- Transizioni di stato gestite

### ✅ Statistiche Mensili
- Report completo per anno/mese
- Breakdown per tipo problema
- Breakdown per tecnico
- Metriche performance

## 🗄️ Database H2 Console

Accedi alla console H2 per query SQL dirette:

**URL**: http://localhost:8080/h2-console

**Credenziali**:
- JDBC URL: `jdbc:h2:mem:bikesharing`
- Username: `sa`
- Password: (vuota)

**Tabelle principali**:
- `bikes`
- `stations`
- `technicians`
- `tickets`

## 📈 Esempi di Query SQL

```sql
-- Ticket per stato
SELECT status, COUNT(*) FROM tickets GROUP BY status;

-- Tecnico con più ticket
SELECT t.first_name, t.last_name, COUNT(tk.id) as ticket_count
FROM technicians t
LEFT JOIN tickets tk ON t.id = tk.assigned_technician_id
GROUP BY t.id
ORDER BY ticket_count DESC;

-- Bici in manutenzione
SELECT bike_code, in_maintenance 
FROM bikes 
WHERE in_maintenance = true;
```

## 🔍 Scenario di Test Completo

### Test: Gestione Giornata con 20 Ticket

1. **Crea 20 ticket** con priorità varie (usa Postman o script)
2. **Assegna automaticamente**: `POST /api/tickets/assign-technicians`
3. **Verifica distribuzione**: Sistema dovrebbe usare 3 tecnici (8+8+4)
4. **Simula lavorazione**:
   - Primo tecnico completa 5 ticket
   - Secondo tecnico ne completa 3
   - Terzo è in progress su 2
5. **Verifica statistiche**: `GET /api/tickets/statistics/2026/3`

## 🐛 Troubleshooting

### Porta 8080 già in uso
```bash
# Cambia porta in application.properties
server.port=8081
```

### Database non inizializzato
- Verifica i log al avvio
- Controlla che `spring.jpa.hibernate.ddl-auto=create-drop`

### Errore assegnazione tecnici
- Verifica che ci siano ticket OPEN
- Verifica che ci siano tecnici attivi
- Controlla che almeno un tecnico abbia spazio (<8 ticket oggi)

## 📝 Note Implementative

### Algoritmo di Assegnazione

```java
// Pseudo-codice
1. Recupera ticket aperti ordinati per priorità (DESC) e data (ASC)
2. Recupera tecnici attivi
3. Per ogni tecnico, conta ticket già assegnati oggi
4. Per ogni ticket:
   - Trova tecnico con minimo carico < 8
   - Assegna ticket
   - Incrementa contatore carico
5. Ritorna riepilogo assegnazioni
```

### Gestione Stato Bici

- `OPEN ticket` → Bici va in manutenzione (non disponibile)
- `COMPLETED ticket` → Bici torna disponibile
- `CANCELLED ticket` → Bici torna disponibile

## 📄 Licenza

Progetto didattico per il Comune di Repetita Juvant.

## 👥 Supporto

Per domande o problemi:
1. Verifica i log dell'applicazione
2. Controlla H2 console per lo stato del database
3. Usa Postman per testare singoli endpoint


## 🇬🇧 English Version

### Bike Sharing Ticketing System

A ticketing and maintenance management system for a municipal bike-sharing service with 100 bikes, 10 stations, and 5 technicians.

### 📋 Main Features

- **Issue Reporting**: Collect user reports (worn brakes, flat tires, broken lights)
- **Optimized Automatic Assignment**: Assign tickets to technicians minimizing workforce usage
- **Daily Limit**: Max 8 interventions per technician per day
- **Status Updates**: Technicians can update repair status
- **Monthly Statistics**: Detailed reports with metrics and analysis
- **Full Management**: Bikes, stations, and technicians

### 🛠️ Technologies Used

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- H2 Database (in-memory)
- Lombok
- Maven

### 🚀 How to Run

```bash
mvn clean install
mvn spring-boot:run