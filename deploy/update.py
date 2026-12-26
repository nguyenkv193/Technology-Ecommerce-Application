"""Pull tested TechStore images. Run as a systemd oneshot, never from the repo."""
import json
import re
import subprocess
import sys
import time
from pathlib import Path
from urllib.request import Request, urlopen

REPO = 'nguyenkv193/Technology-Ecommerce-Application'
API = 'https://api.github.com/repos/' + REPO
REGISTRY = 'ghcr.io/' + REPO.lower()
STATE = Path('/var/lib/techstore')
APP = Path('/home/ubuntu/app')
SERVICES = ('backend', 'ai-service', 'frontend', 'admin')
PUBLIC = ('VITE_GOOGLE_OAUTH_ENABLED', 'VITE_CRISP_WEBSITE_ID', 'VITE_VIETQR_BANK_ID',
          'VITE_VIETQR_BANK_NAME', 'VITE_VIETQR_ACCOUNT_NO', 'VITE_VIETQR_ACCOUNT_NAME')
COMPOSE = ['docker', 'compose', '-p', 'techstoreaws', '-f', 'docker-compose.yml',
           '-f', 'compose.aws.yaml']


def run(*cmd, capture=False):
    return subprocess.run(cmd, check=True, text=True, cwd=APP,
                          stdout=subprocess.PIPE if capture else None).stdout


def api(path):
    with urlopen(Request(API + path, headers={'User-Agent': 'TechStore-EC2'}), timeout=20) as r:
        return json.load(r)


def latest():
    runs = api('/actions/workflows/ci.yml/runs?branch=main&event=push&status=success&per_page=1')['workflow_runs']
    if not runs:
        return None
    job = runs[0]
    if (job['event'] == 'push' and job['head_branch'] == 'main' and
            job['head_repository']['full_name'] == REPO and job['conclusion'] == 'success'
            and re.fullmatch('[0-9a-f]{40}', job['head_sha'])):
        return job['head_sha']
    raise ValueError('Unexpected workflow run')


def image_tags(tree):
    if tree['truncated']:
        raise ValueError('Incomplete Git tree')
    paths = {item['path']: item['sha'] for item in tree['tree']}
    if 'deploy/update.py' not in paths:
        return {}
    images = {}
    for service in SERVICES:
        folder = 'aiservice' if service == 'ai-service' else service
        package = 'frontend' if service == 'admin' else service
        sha = paths[folder]
        if not re.fullmatch('[0-9a-f]{40}', sha):
            raise ValueError('Invalid tree SHA')
        images[service] = f'{REGISTRY}-{package}:v1-{service}-{sha}'
    return images


def save(name, obj):
    tmp = STATE / (name + '.tmp')
    tmp.write_text(json.dumps(obj))
    tmp.replace(STATE / name)


def load(name):
    path = STATE / name
    return json.loads(path.read_text()) if path.exists() else {}


def initial():
    images = {}
    for service in SERVICES:
        container = 'techstore-' + service
        image = run('docker', 'inspect', '-f', '{{.Image}}', container, capture=True).strip()
        images[service] = 'techstore-bootstrap:' + service
        run('docker', 'tag', image, images[service])
    return {'sha': 'bootstrap', 'images': images}


def public_config():
    args = json.loads(run(*COMPOSE, 'config', '--format', 'json', capture=True))['services']['frontend']['build']['args']
    return 'globalThis.techStoreConfig = ' + json.dumps({k: args[k] for k in PUBLIC}) + ';'


def apply(release):
    override = {'services': {s: {'image': release['images'][s]} for s in SERVICES}}
    if release['sha'] != 'bootstrap':
        config = STATE / 'store-config.js'
        data = public_config()
        if not config.exists() or config.read_text() != data:
            config.write_text(data)
            config.chmod(0o644)
        override['services']['frontend']['volumes'] = [
            str(config) + ':/usr/share/nginx/html/store-config.js:ro']
    save('images.json', override)
    run(*COMPOSE, '-f', str(STATE / 'images.json'), 'up', '-d', '--no-build',
        '--no-deps', '--pull', 'never', '--wait', '--wait-timeout', '180', *SERVICES)
    for attempt in range(12):
        try:
            for domain, path in [('techstorevn', '/'), ('techstorevn-admin', '/'),
                                 ('techstorevn', '/api/v1/health'), ('techstorevn', '/api/v1/products?size=1')]:
                host = domain + '.duckdns.org'
                body = run('curl', '-fsS', '--max-time', '8', '--resolve', host + ':443:127.0.0.1',
                           'https://' + host + path, capture=True)
                if path == '/':
                    if 'id="app"' not in body:
                        raise ValueError('Unexpected HTML')
                elif not json.loads(body)['success']:
                    raise ValueError('API not ready')
            return
        except (subprocess.CalledProcessError, ValueError, KeyError):
            if attempt == 11:
                raise
            time.sleep(5)


def deploy(current, candidate):
    save('pending', {'old': current, 'new': candidate})
    try:
        apply(candidate)
    except Exception:
        print('Health check failed. Restoring', current['sha'], flush=True)
        apply(current)
        save('failed', candidate['sha'])
        (STATE / 'pending').unlink()
        raise
    save('previous', current)
    save('current', candidate)
    (STATE / 'pending').unlink()
    print('Active release:', candidate['sha'], flush=True)


def clean():
    keep = {tag for name in ('previous', 'current') for tag in load(name)['images'].values()}
    tags = run('docker', 'image', 'ls', '--format', '{{.Repository}}:{{.Tag}}', capture=True)
    for tag in tags.splitlines():
        if tag not in keep and (tag.startswith('techstore-bootstrap:') or
                (tag.startswith(REGISTRY + '-') and ':v1-' in tag)):
            subprocess.run(['docker', 'image', 'rm', tag], check=False)


def main():
    if load('pending'):
        pending = load('pending')
        apply(pending['old'])
        save('current', pending['old'])
        save('failed', pending['new']['sha'])
        (STATE / 'pending').unlink()
        return
    current = load('current')
    if not current:
        current = initial()
        save('current', current)
    if sys.argv[1:] == ['rollback']:
        previous = load('previous')
        if not previous:
            raise RuntimeError('No previous release')
        save('failed', current['sha'])
        deploy(current, previous)
        return
    sha = latest()
    if not sha or sha in (current['sha'], load('failed'), load('ignored')):
        return
    tags = image_tags(api('/git/trees/' + sha + '?recursive=1'))
    if not tags:
        save('ignored', sha)
        return
    if tags == current['images']:
        save('current', {'sha': sha, 'images': tags})
        return
    for service, tag in tags.items():
        if current['images'][service] != tag:
            run('docker', 'pull', tag)
    if latest() == sha:
        if tags['backend'] != current['images']['backend']:
            backup = STATE / 'before-backend.dump.tmp'
            with backup.open('wb') as stream:
                backup.chmod(0o600)
                subprocess.run(['docker', 'exec', 'techstore-postgres-17', 'pg_dump',
                                '-Fc', '-O', '-x', '-U', 'techstore_user', 'techstore_db'],
                               stdout=stream, check=True)
            backup.replace(STATE / 'before-backend.dump')
        deploy(current, {'sha': sha, 'images': tags})
        clean()


if __name__ == '__main__':
    main()
