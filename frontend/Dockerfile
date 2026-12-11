# ---------- 构建阶段 ----------
FROM node:22-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .
ARG VITE_DIFY_BASE_URL=http://localhost
ARG VITE_DIFY_TOKEN=
ENV VITE_DIFY_BASE_URL=$VITE_DIFY_BASE_URL
ENV VITE_DIFY_TOKEN=$VITE_DIFY_TOKEN
RUN npm run build

# ---------- 运行阶段 ----------
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80
