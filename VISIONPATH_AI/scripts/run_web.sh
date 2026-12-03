#!/bin/sh
cd "$(dirname "$0")/../web" || exit 1
[ -f .env ] || cp .env.example .env
npm install && npm run dev
