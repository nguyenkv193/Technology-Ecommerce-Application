# TechStore EC2 delivery

A successful push workflow on main publishes four linux/amd64 images to GHCR.
EC2 checks the public GitHub Actions API once two minutes after boot.
There is no periodic release check. When CI completes successfully for a push
to main, deploy.yml requests a release check via AWS Systems Manager.
The job only confirms submission. Follow the Run Command link in its summary
to confirm delivery and check the active SHA on EC2. If the host is offline,
the boot check picks up the latest successful build. If delivery fails while
online, start the service manually. A PR, a feature branch or a manual CI run
cannot trigger a rollout. Protect main and review workflow and application
changes before merging. The public GHCR packages must stay readable.

The GitHub OIDC provider uses audience sts.amazonaws.com. The production role
TechStoreGithubDeploy uses trust.json and send.json. It can send only the
TechStoreDeploy document (command.json) to the specified Mumbai instance.
The command accepts no parameters. The runner never checks out repository code.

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
sudo systemctl stop techstore-update.timer 2>/dev/null || true
sudo install -m 0644 techstore-update.{service,timer} /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable techstore-update.timer
sudo systemctl start techstore-update.service
sudo journalctl -u techstore-update.service -n 40
sudo cat /var/lib/techstore/current
```

The first run tags the installed images for rollback. Each release pulls
changed images first, backs up Postgres before a backend update, waits for
Docker health and requests both sites and the API through local HTTPS.
The release can cause brief downtime. A failed rollout restores the previous
images and blocks that SHA. An interrupted rollout is recovered on the next
service invocation. Fix forward using a new main commit. To retry a transient failed rollout
after diagnosis, remove only /var/lib/techstore/failed and start the service.

## Manual rollback

```sh
sudo flock -n /var/lib/techstore/update.lock python3 /opt/techstore/update.py rollback
```

Rollback restores images only. Keep Flyway migrations backwards compatible.
For incompatible changes pause deployments before merging and plan a maintenance
window. The latest pre-update dump at /var/lib/techstore/before-backend.dump
is local to the same disk, is replaced on the next backend release, and is
never automatically restored. Arrange separate off-host backups for durability.
