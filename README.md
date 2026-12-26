# WhatsApp Web clone

A real-time chat app in the style of WhatsApp Web, with live messages, online status and file sharing.

![A conversation with a new message](./whatsapp_fe/public/images/ss/sendingMessage.PNG)

## Features

- Sign up and log in with JWT authentication
- Live conversations over Socket.IO
- Send several images, PDFs and documents at once
- Sent, delivered and read ticks, unread counts and last seen
- Group chats with an admin, members, name and picture
- Reply to, react to, edit and delete messages
- Search inside a chat and get notifications for new messages
- Works on phones, tablets and desktops

## Built with

- **Frontend:** React, Redux Toolkit, Tailwind CSS, Vite
- **Backend:** Java 21, Spring Boot, PostgreSQL, Redis, Socket.IO, Amazon S3
- **Hosting:** AWS EC2, Docker, Caddy, Terraform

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
```

4. Start PostgreSQL, Redis, the local S3 file storage and the backend. Flyway creates the tables on first start.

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
| Redis      | 6379 |
| S3 storage | 9090 |

## Tests

The backend tests start their own containers, so Docker must be running.

```bash
cd whatsapp_be
mvn test
```

## Deploy to AWS

Terraform creates one EC2 server that runs the frontend, backend, PostgreSQL and Redis in Docker, and a private S3 bucket for photos and files. Caddy gets the HTTPS certificate. The server deploys the `main` branch from GitHub, so merge your changes first.

1. Install the tools and sign in to AWS.

```bash
brew install awscli hashicorp/tap/terraform
aws configure
```

2. Set your domain. The default region is Mumbai (`ap-south-1`); add `region = "..."` to change it.

```bash
cd deploy/terraform
cp terraform.tfvars.example terraform.tfvars
```

3. Create everything. Terraform shows the plan and asks before it starts.

```bash
terraform init
terraform apply
```

4. Add the `dns_record` from the output at your domain provider. The first build takes several minutes, then the app opens at the `url` from the output.

Keep `terraform.tfstate` safe. Terraform needs it to change or remove the server, and it is not committed.

### Look after the server

Open the `server_shell` link from the output to get a shell in the browser.

| Task | Command |
|---|---|
| Deploy the latest `main` | `cd /opt/whatsapp && sudo git pull && sudo docker compose -f deploy/compose.yml up -d --build` |
| See the logs | `sudo docker compose -f /opt/whatsapp/deploy/compose.yml logs -f` |
| See the first setup log | `sudo cat /var/log/cloud-init-output.log` |
| Back up the database to a file | `sudo docker compose -f /opt/whatsapp/deploy/compose.yml exec -T postgres pg_dump -U whatsapp whatsapp > ~/whatsapp.sql` |

The database lives on the server's disk and is not backed up automatically. `terraform destroy` deletes the server and the database. It stops at the S3 bucket if that still holds files, so empty the bucket first.
