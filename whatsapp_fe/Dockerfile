FROM node:24-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci
COPY . .
ARG VITE_API_ENDPOINT=/api/v1
ARG VITE_SOCKET_ENDPOINT=/
RUN npm run build

FROM caddy:2-alpine
COPY --from=build /app/build /srv
