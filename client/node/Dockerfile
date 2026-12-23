# syntax=docker/dockerfile:1
# Serves the built app with `vite preview`, which also hosts the Node runner
# endpoint (/runner/run), so this image needs Node at runtime, not just nginx.

FROM node:24-alpine
RUN npm install -g pnpm@12.15.0
WORKDIR /app
COPY package.json pnpm-lock.yaml ./
RUN --mount=type=cache,target=/root/.local/share/pnpm/store \
    pnpm install --frozen-lockfile
COPY . .
RUN pnpm build
EXPOSE 4173
CMD ["pnpm", "preview", "--host", "0.0.0.0", "--port", "4173"]
