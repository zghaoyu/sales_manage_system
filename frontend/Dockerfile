FROM node:22-alpine AS build

ARG APP_NAME
ARG VUE_APP_API_BASE_URL
ARG VUE_APP_FEISHU_APP_ID
ENV VUE_APP_API_BASE_URL=$VUE_APP_API_BASE_URL
ENV VUE_APP_FEISHU_APP_ID=$VUE_APP_FEISHU_APP_ID
WORKDIR /workspace

COPY frontend/${APP_NAME}/package*.json ./frontend/${APP_NAME}/
WORKDIR /workspace/frontend/${APP_NAME}

RUN test -n "$APP_NAME"
RUN if [ -f package-lock.json ]; then npm ci --workspaces=false; else npm install --workspaces=false; fi

COPY frontend/${APP_NAME} ./
RUN npm run build

FROM nginx:1.27-alpine

ARG APP_NAME
COPY deploy/nginx/spa.conf /etc/nginx/conf.d/default.conf
COPY --from=build /workspace/frontend/${APP_NAME}/dist /usr/share/nginx/html

EXPOSE 80
