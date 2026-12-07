# ---- 1단계: 빌드 (Node로 React → 정적 파일 dist/ 생성) ----
FROM node:22-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build

# ---- 2단계: 서빙 (nginx가 정적 파일 제공 + /api 는 백엔드로 전달) ----
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80
