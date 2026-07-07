# TLS certificates for the sample Nginx config

This directory is mounted read-only into the `nginx` container at `/etc/nginx/certs`.
It ships empty (certs are never committed) - generate your own before running `docker compose up`.

## Local / demo: self-signed certificate

```bash
openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
  -keyout nginx/certs/privkey.pem \
  -out nginx/certs/fullchain.pem \
  -subj "/CN=localhost"
```

Browsers will show a certificate warning for a self-signed cert - that's expected for local/demo use.

## Production: real certificate

Replace `fullchain.pem` and `privkey.pem` with a CA-issued certificate, e.g. via
[certbot](https://certbot.eff.org/) (Let's Encrypt):

```bash
certbot certonly --standalone -d your-domain.example.com
cp /etc/letsencrypt/live/your-domain.example.com/fullchain.pem nginx/certs/
cp /etc/letsencrypt/live/your-domain.example.com/privkey.pem nginx/certs/
```

Set up a renewal cron/systemd timer (certbot installs one by default) and reload nginx
(`docker compose exec nginx nginx -s reload`) after each renewal.
