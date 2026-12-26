import tempfile
import unittest
from pathlib import Path
from unittest.mock import call, patch

import update


def tree():
    return {'truncated': False, 'tree': [
        {'path': path, 'sha': str(i) * 40} for i, path in enumerate(
            ['deploy/update.py', 'admin', 'frontend', 'aiservice', 'backend'])]}


class UpdateTests(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.enterContext(patch.object(update, 'STATE', Path(directory.name)))
        self.enterContext(patch.object(update.sys, 'argv', ['update.py']))
        self.old = {'sha': 'old', 'images': {s: s for s in update.SERVICES}}
        self.new = {'sha': 'new', 'images': update.image_tags(tree())}
        update.save('current', self.old)

    def test_only_passed_main_push_is_accepted(self):
        job = dict(event='push', head_branch='main', conclusion='success',
                   head_repository={'full_name': update.REPO}, head_sha='a' * 40)
        with patch.object(update, 'api', return_value={'workflow_runs': [job]}):
            self.assertEqual(update.latest(), job['head_sha'])
            for field, bad in [('head_branch', 'feature'), ('event', 'pull_request'),
                               ('conclusion', 'failure'), ('head_sha', 'bad')]:
                with patch.dict(job, {field: bad}), self.assertRaises(ValueError):
                    update.latest()

    def test_service_tags(self):
        tags = self.new['images']
        self.assertTrue(tags['admin'].endswith('-frontend:v1-admin-' + '1' * 40))
        self.assertTrue(tags['ai-service'].endswith('-ai-service:v1-ai-service-' + '3' * 40))
        self.assertEqual(update.image_tags({'tree': [], 'truncated': False}), {})

    @patch.object(update, 'apply')
    def test_failed_rollout(self, apply):
        apply.side_effect = [RuntimeError(), None]
        with self.assertRaises(RuntimeError):
            update.deploy(self.old, self.new)
        self.assertEqual(apply.call_args_list, [call(self.new), call(self.old)])
        self.assertEqual(update.load('current'), self.old)
        self.assertEqual(update.load('failed'), 'new')
        self.assertFalse(update.load('pending'))

    @patch.object(update, 'apply')
    def test_interrupted_rollout(self, apply):
        update.save('pending', {'old': self.old, 'new': self.new})
        update.main()
        apply.assert_called_once_with(self.old)
        self.assertEqual(update.load('current'), self.old)

    @patch.object(update, 'apply')
    def test_keep_previous(self, apply):
        update.deploy(self.old, self.new)
        self.assertEqual(update.load('previous'), self.old)
        self.assertEqual(update.load('current'), self.new)

    @patch.object(update, 'apply')
    @patch.object(update, 'run', side_effect=RuntimeError('registry unavailable'))
    @patch.object(update, 'api', return_value=tree())
    @patch.object(update, 'latest', return_value='new')
    def test_pull_failure_leaves_live_app_alone(self, latest, api, run, apply):
        with self.assertRaises(RuntimeError):
            update.main()
        apply.assert_not_called()
        self.assertEqual(update.load('current'), self.old)
