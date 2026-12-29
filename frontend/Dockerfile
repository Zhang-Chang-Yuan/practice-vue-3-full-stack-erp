# ---------- 构建阶段：Node 打静态包 ----------
FROM node:20-alpine AS build
WORKDIR /build

COPY package*.json ./
RUN npm install --registry=https://registry.npmmirror.com --no-audit --no-fund

COPY . .
RUN npm run build

# ---------- 运行阶段：Nginx ----------
FROM nginx:1.27-alpine
ENV TZ=Asia/Shanghai
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist /usr/share/nginx/html
EXPOSE 80
