# WhatsApp Web clone

A real-time chat app in the style of WhatsApp Web, with live messages, online status and file sharing.

![A conversation with a new message](./whatsapp_fe/public/images/ss/sendingMessage.PNG)

## Features

- Sign up and log in with JWT authentication
- Live conversations over Socket.IO
- Send several images, PDFs and documents at once

## Built with

- **Frontend:** React, Redux Toolkit, Tailwind CSS, Vite
- **Backend:** Java 21, Spring Boot, PostgreSQL, Socket.IO

## Screenshots

| Sending files | Images in a chat |
|---|---|
| ![Sending several files](./whatsapp_fe/public/images/ss/MultipleFiles.PNG) | ![Images sent in a chat](./whatsapp_fe/public/images/ss/ImagesSent.PNG) |

## Run it locally

You need Java 21, Maven, Node.js and Docker.

1. Clone the repo and install the frontend.

```bash
git clone https://github.com/arsh459/whatsapp.git
cd whatsapp/whatsapp_fe
npm install
```

2. Create `whatsapp_be/.env` from the example and replace both token secrets with random strings of at least 32 characters (`openssl rand -hex 32`).

```bash
cd whatsapp_be
cp .env.example .env
```

3. Create `whatsapp_fe/.env`.

```bash
VITE_API_ENDPOINT=http://localhost:8000/api/v1
VITE_SOCKET_ENDPOINT=http://localhost:8001
VITE_CLOUD_NAME=<your cloudinary cloud name>
VITE_CLOUD_SECRET=<your cloudinary unsigned upload preset>
```

4. Start PostgreSQL and the backend. Flyway creates the tables on first start.

```bash
cd whatsapp_be
docker compose up -d
mvn spring-boot:run
```

5. Start the frontend.

```bash
cd whatsapp_fe
npm start
```

| Service    | Port |
| ---------- | ---- |
| Frontend   | 3000 |
| REST API   | 8000 |
| Socket.IO  | 8001 |
| PostgreSQL | 5432 |

## Tests

The backend tests start their own PostgreSQL container, so Docker must be running.

```bash
cd whatsapp_be
mvn test
```
