# MatchMe Ride-Sharing Partner Matching App

A mobile-friendly web application that matches drivers and passengers based on travel preferences, personality, and proximity. Users can connect with compatible matches and communicate through real-time chat.

## Project Overview

- Users can:
  - Register and log in securely using email and password
  - Create and manage their profile, bio, and matching preferences
  - Receive up to 10 recommendations based on compatibility
  - Send and manage connection requests
  - Chat with connected users in real time
- Matching logic:
  - Users are first filtered by hard constraints (location, role, gender preferences)
  - Remaining users are ranked using a weighted scoring system based on shared attributes

## Tech Stack

- Frontend: TypeScript, React
- Backend: Java 21, Spring Boot, STOMP
- Database: PostgreSQL

## Running the Application with Docker

### Prerequisites

- Docker Desktop installed
- To verify installation: `docker --version`

### Run

- Development mode: `docker compose up`
- Production mode: `docker compose -f compose.prod.yaml up --build`

### Access

- Frontend: `http://localhost:3000`
- Backend: `http://localhost:8080`

### Stop

- Development mode: `Ctrl + C` or `docker compose down`
- Production mode: `Ctrl + C` or `docker compose -f compose.prod.yaml down`

## How to Use the App

### Register and Log In

- Create an account using a unique email address and password
- Log in to access the application

### Complete Your Profile

- Add a profile picture and display name
- Fill in `About me`, bio data, and matching preferences
- Profile completion is required before receiving recommendations

### Get Recommendations

- View up to 10 recommended users based on compatibility
- Recommendations are:
  - Filtered by location, role, and gender preferences
  - Ranked using a weighted matching score
- You can `connect` or `dismiss` a recommendation

### Manage Connections

- View incoming connection requests
- Accept or reject requests
- Connected users appear in your connections list
- You can disconnect at any time

### Chat

- Chat is available only between connected users
- Messages are delivered in real time
- Chats are ordered by most recent activity
- Unread messages and typing indicators are shown
- Online/offline indicator is shown on profiles and chat list

## Recommendation Logic

Recommendations are generated in two steps:

1. Filtering (hard constraints) - Users are excluded if they do not meet:

- Distance within preferred radius
- Matching roles (Driver/Passenger)
- Matching gender preferences

2. Ranking (scoring system) - Remaining users are ranked using a weighted compatibility score based on:

- Similarity in talkative level
- Shared music preferences
- Shared travel patterns
- Overlapping travel destinations
- Proximity

Up to 10 highest-ranked users are returned as recommendations

## API Endpoints

The key API endpoints as described in the task are listed here:

- `GET /api/users/{id}` - returns user's name and link to profile picture
- `GET /api/users/{id}/profile` - returns `about me` data
- `GET /api/users/{id}/bio` - returns user's biographical data
- `GET /me` - shortcut for `GET /api/users/{id}`
- `GET /me/profile` - shortcut for `GET /api/users/{id}/profile`
- `GET /me/bio` - shortcut for `GET /api/users/{id}/bio`
- `GET /recommendations` - returns a maximum of 10 recommendations, containing only the `id`
- `GET /connections` - returns a list connected profiles, containing only the `id`

## Seeding Users

- `GET /api/seed?amount={amount}` to seed `{amount}` users with randomly generated value

## Contributors

- Bacon Chan
- Vladyslav Havrilov
- Magdaleena Teinemaa
