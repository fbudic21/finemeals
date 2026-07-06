# finemeals

## Prije pokretanja
Prije pokretanja projekata potrebno je instalirati:
- Java 25
- Maven
- Node.js
- Docker Desktop

## 1. Pokretanje baze podataka
U root direktoriju: docker-compose up -d postgres

## 2. Pokretanje poslužitelja
U direktoriju finemeals-backend: mvn spring-boot:run

## 3. Pokretanje klijenta
U direktoriju finemeals-frontend: npm install
Nakon završteka npm install komande: npm run dev

## 4. Dostupnost
Poslužitelj je dostupan na: http://localhost:8080
Klijent je dostupan na: http://localhost:5173
