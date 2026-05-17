# StatMind

StatMind is a full-stack AI statistics analyzer. Upload CSV data, ask a statistical question, and receive a clean text analysis powered by Groq's `llama3-70b-8192` model. Past analyses are stored in MongoDB.

## Stack

- Backend: Spring Boot 3.x, Java 21
- Frontend: React, Vite
- Database: MongoDB
- AI: Groq API through `RestTemplate`
- Backend port: `8080`
- Frontend port: `3000`

## Project Structure

```text
StatMind/
  pom.xml
  src/main/java/com/statmind/
  src/main/resources/application.properties
  frontend/
    package.json
    index.html
    src/
```

## Prerequisites

- Java 21
- Maven 3.9+
- Node.js 20+
- MongoDB running locally or a MongoDB connection string
- Groq API key

## Backend Setup

Set environment variables in PowerShell:

```powershell
$env:GROQ_API_KEY="your_groq_api_key"
$env:MONGODB_URI="mongodb://localhost:27017/statmind"
```

Start the Spring Boot API:

```powershell
mvn spring-boot:run
```

The API runs at:

```text
http://localhost:8080
```

### Backend Configuration

All backend configuration is in `src/main/resources/application.properties`.

```properties
server.port=8080
spring.data.mongodb.uri=${MONGODB_URI:mongodb://localhost:27017/statmind}
groq.api.key=${GROQ_API_KEY:}
groq.api.url=${GROQ_API_URL:https://api.groq.com/openai/v1/chat/completions}
groq.api.model=${GROQ_MODEL:llama3-70b-8192}
```

### API Endpoints

Analyze CSV data:

```http
POST /api/analyze
Content-Type: application/json
```

```json
{
  "csvData": "name,score\nA,10\nB,15",
  "question": "What is the average score?"
}
```

Get analysis history:

```http
GET /api/history
```

## Frontend Setup

Open a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

The React app runs at:

```text
http://localhost:3000
```

Optional frontend API override:

```powershell
$env:VITE_API_BASE_URL="http://localhost:8080"
```

## Production Build

Build the backend:

```powershell
mvn clean package
```

Build the frontend:

```powershell
cd frontend
npm run build
```

## Notes

- CORS is configured for `http://localhost:3000`.
- The backend stores completed analyses in the `analyses` MongoDB collection.
- CSV input is limited by `MAX_CSV_CHARACTERS`, defaulting to `80000`.
- The UI uses JetBrains Mono and only black and white colors.
