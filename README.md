# Whatsapp Web Clone

It is a web application in which realtime conversation can happen between multiple users just like whatsapp web.

## Table of Contents

- [Project Overview](#project-overview)
- [Getting Started](#getting-started)
  - [Installation](#installation)

## Project Overview

### Key Features

- Login, Signup using jwt Authentication.
- Realtime user conversation using web socket.
- Multiple Images/pdf/docs sending functionality.

### Technologies Used

- React.js, Java 21, Spring Boot, PostgreSQL, Socket.IO
- Redux, Slices
- Tailwind Css

### Screenshots/Demo

- Login Page

![Login Page](./whatsapp_fe/public/images/ss/LoginPage.PNG)

- Register Page

![Register Page](./whatsapp_fe/public/images/ss/RegisterPage.PNG)

- Registering User

![Registering User](./whatsapp_fe/public/images/ss/Registering.PNG)

- Sending message to Muskan

![Registering User](./whatsapp_fe/public/images/ss/sendingMessage.PNG)

- Sending pdf to Arsh and he is online

![Registering User](./whatsapp_fe/public/images/ss/PdfSent.PNG)

- Sending multiple files

![Registering User](./whatsapp_fe/public/images/ss/MultipleFiles.PNG)

- Images sent to Arsh and he is online

![Registering User](./whatsapp_fe/public/images/ss/ImagesSent.PNG)

## Getting Started

Providing the steps to run application in your local machine.

### Installation

1. Clone the repository into your local machine.

```bash
# Cloning repository
git clone https://github.com/arsh459/whatsapp.git
```

2. Install the frontend dependencies.

```bash
cd whatsapp_fe
npm install
```

### Run the application

You need Java 21, Maven, Node.js and Docker.

1. Create `whatsapp_be/.env` from the example and replace both token secrets with random strings of at least 32 characters (`openssl rand -hex 32`).

```bash
cd whatsapp_be
cp .env.example .env
```

2. Create `whatsapp_fe/.env`.

```bash
VITE_API_ENDPOINT=http://localhost:8000/api/v1
VITE_SOCKET_ENDPOINT=http://localhost:8001
VITE_CLOUD_NAME=<your cloudinary cloud name>
VITE_CLOUD_SECRET=<your cloudinary unsigned upload preset>
```

3. Start PostgreSQL and the backend. Flyway creates the tables on first start.

```bash
cd whatsapp_be
docker compose up -d
mvn spring-boot:run
```

4. Start the frontend.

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

### Tests

The backend tests start their own PostgreSQL container, so Docker must be running.

```bash
cd whatsapp_be
mvn test
```
