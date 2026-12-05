<!-- # Study Flow
A studies tracking project, made for tracking time spent, helping understand where the user lacks and keep consistency.

## About

### Problem
I am studying foreign languages, but i find it difficult to maintain consistency and track my progress over time.

### Solution
Create a platform where study sessions about either specific topics or broader subjects can be tracked.

### Tech Stack
  <a href="https://skillicons.dev">
    <img src="https://skillicons.dev/icons?i=java,spring,react,docker&theme=dark"/>
  </a>

### Goal
Besides addressing a personal need, i want to continue developing my backend skills using a language I am already familiar with, Java, while learning more about <strong>Messaging Systems</strong> and <strong>AI integration with Retrieval-Augmented Generation (RAG) Systems</strong> -->

# Study Flow

A studies tracking project, made for tracking time spent, helping understand where the user lacks and keep consistency.

<p>
  <img height="40" src="https://cdn.simpleicons.org/openjdk" alt="Java"/>
  <img height="40" src="https://cdn.simpleicons.org/springboot" alt="Spring Boot"/>
  <img height="40" src="https://cdn.simpleicons.org/postgresql" alt="PostgreSQL"/>
  <img height="40" src="https://cdn.simpleicons.org/react" alt="React"/>
  <img height="40" src="https://cdn.simpleicons.org/typescript" alt="TypeScript"/>
  <img height="40" src="https://cdn.simpleicons.org/vite" alt="Vite"/>
  <img height="40" src="https://cdn.simpleicons.org/docker" alt="Docker"/>
  <img height="40" src="https://cdn.simpleicons.org/n8n" alt="n8n"/>
</p>

## About

### Problem
I am studying foreign languages, but I find it difficult to maintain consistency and track my progress over time.

### Solution
Create a platform where study sessions about either specific topics or broader subjects can be tracked.

### Goal
Besides addressing a personal need, I want to continue developing my backend skills using a language I am already familiar with, Java, while learning more about <strong>Messaging Systems</strong> and <strong>AI integration with RAG (Retrieval-Augmented Generation) systems</strong>.

## Description

Study Flow lets you log every study session with its subject, topic, activity type, start and finish times, status and personal notes. Sessions are listed on a dashboard, so you can see how much time you have been dedicating to each subject and keep your study routine consistent.

Main features:

- Account registration and login with JWT authentication
- Create, list, update and finish study sessions
- Each user only has access to their own sessions

### Architecture

| Layer          | Technologies |
|----------------|--------------|
| **Backend**    | ![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white) |
| **Frontend**   | ![React](https://img.shields.io/badge/React-20232A?style=flat-square&logo=react&logoColor=61DAFB) ![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=flat-square&logo=typescript&logoColor=white) ![Vite](https://img.shields.io/badge/Vite-646CFF?style=flat-square&logo=vite&logoColor=white) |
| **Database**   | ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white) |
| **Automation** | ![n8n](https://img.shields.io/badge/n8n-EA4B71?style=flat-square&logo=n8n&logoColor=white) |
| **Infra**      | ![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white) |

## Requirements

- [Docker](https://docs.docker.com/get-docker/) with Docker Compose (Docker Desktop includes both)
- Git

Java and Node.js do not need to be installed, since everything runs inside containers.

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/mateusty/study-flow.git
cd study-flow
```

### 2. Configure the environment variables

Copy the example file and fill in the values:

```bash
cp .env.example .env
```

| Variable           | Description                                                    |
|--------------------|----------------------------------------------------------------|
| `DB_PASSWORD`      | Password for the PostgreSQL `postgres` user                    |
| `JWT_SECRET`       | Secret used to sign JWTs (at least 32 characters)              |
| `N8N_DB_NAME`      | Database used by n8n (`n8n`, created by `database/init.sql`)  |
| `N8N_DB_USERNAME`  | n8n database user                                              |
| `N8N_DB_PASSWORD`  | n8n database password                                          |
| `N8N_WEBHOOK_URL`  | n8n webhook URL used by the backend                            |

You can generate a strong JWT secret with:

```bash
openssl rand -base64 48
```

### 3. Run the project

```bash
docker compose up --build
```

On Windows you can also run `start.bat`, which starts the containers and opens the app in the browser.

Once everything is up:

- Frontend: http://localhost:5173
- Backend API: http://localhost:8080
- n8n: http://localhost:5678

### Stopping

```bash
docker compose down
```

To also delete the database data (useful after schema changes during development):

```bash
docker compose down -v
```

## TODO