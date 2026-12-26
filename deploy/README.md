# TechStore EC2 delivery

A successful push workflow on main publishes four linux/amd64 images to GHCR.
EC2 checks the public GitHub Actions API two minutes after boot and every
five minutes while running. A PR, a feature branch or a manual workflow run
cannot trigger a rollout. Protect main and review workflow and application
changes before merging. The public GHCR packages must stay readable.

## Release format

The v1 tag consists of the service name and the Git tree ID of its build
directory. Admin tags share the frontend package. CI skips an existing
tag, so change the service directory to rebuild it (including for base image
refreshes). Keep the tag format in the workflow and updater in sync.
Only the four application images are deployed. Changes to Compose, Caddy,
systemd or the updater require separate operator review and installation.
The production frontend reads the six public Google, Crisp and VietQR settings
from store-config.js generated from Compose build args on EC2. Never put a
secret in these settings.

## Host setup

The Ubuntu host must already run project techstoreaws in /home/ubuntu/app
with docker-compose.yml, compose.aws.yaml, .env and deploy/Caddyfile.
Use Docker Compose v2 with Docker, Python 3.11+, curl, flock and systemd.
The database service uses techstore_user and techstore_db.
From a reviewed copy of this directory run

```sh
python3 -B -m unittest discover -s . -v
sudo install -d /opt/techstore
sudo install -m 0644 update.py /opt/techstore/
sudo install -m 0644 techstore-update.{service,timer} /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable --now techstore-update.timer
sudo systemctl start techstore-update.service
sudo journalctl -u techstore-update.service -n 40
sudo cat /var/lib/techstore/current
```

The first run tags the installed images for rollback. Each release pulls
changed images first, backs up Postgres before a backend update, waits for
Docker health and requests both sites and the API through local HTTPS.
The release can cause brief downtime. A failed rollout restores the previous
images and blocks that SHA. An interrupted rollout is recovered on the next
poll. Fix forward using a new main commit. To retry a transient failed rollout
after diagnosis, remove only /var/lib/techstore/failed and start the service.

## Manual rollback

```sh
sudo systemctl stop techstore-update.timer
sudo flock -n /var/lib/techstore/update.lock python3 /opt/techstore/update.py rollback
sudo systemctl start techstore-update.timer
```

Rollback restores images only. Keep Flyway migrations backwards compatible.
For incompatible changes stop the timer before merging and plan a maintenance
window. The latest pre-update dump at /var/lib/techstore/before-backend.dump
is local to the same disk, is replaced on the next backend release, and is
never automatically restored. Arrange separate off-host backups for durability.
