"""The badge core still serves badges after the extras were removed."""
import json
import os
import pathlib
import sys
import tempfile
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "server"))

import badges  # noqa: E402
import bot  # noqa: E402
import panel  # noqa: E402
import seed  # noqa: E402


class BadgeCoreTest(unittest.TestCase):
    def setUp(self):
        self.home = tempfile.TemporaryDirectory()
        self.addCleanup(self.home.cleanup)
        self.db = os.path.join(self.home.name, "badges.db")
        self.who = os.path.join(self.home.name, "admin.txt")
        with open(ROOT / "badges.json", "rb") as source:
            with open(os.path.join(self.home.name, "badges.json"), "wb") as target:
                target.write(source.read())
        for module, name, value in ((badges, "DB", self.db), (badges, "WHO", self.who),
                                    (seed, "HERE", self.home.name)):
            before = getattr(module, name)
            setattr(module, name, value)
            self.addCleanup(setattr, module, name, before)
        badges.invalidate_public_cache()
        self.assertEqual(seed.main(), 0)

    def test_public_claim_and_bot_badge_lookup(self):
        data = badges.public()
        self.assertIn("free_until", data)
        by_id = {badge["id"]: badge for badge in data["badges"]}
        self.assertIn("owner", by_id)
        self.assertIn("old", by_id)
        self.assertIn("7551880794956989495", by_id["owner"]["users"])
        self.assertTrue(by_id["owner"]["image"].startswith("owner.png?v="))

        code, held = badges.claim("7551880794956989495", "127.0.0.1")
        self.assertEqual(code, 200)
        self.assertFalse(held["proved"])
        self.assertEqual([one["id"] for one in held["badges"]], ["owner"])

        self.assertEqual(bot.badges_of("7551880794956989495"),
                         [{"id": "owner",
                           "text": by_id["owner"]["text_ru"] or by_id["owner"]["text"]}])

    def test_public_etag_and_panel_page(self):
        data, tag = badges.public_cached()
        self.assertEqual(tag[0], '"')
        payload = json.loads(data)
        self.assertIn("now", payload)
        self.assertIn("owner", [one["id"] for one in payload["badges"]])
        page = panel.main_page(
            [{"id": "owner", "colour": "8DD1B0", "image": "owner.png",
              "text": "The owner", "worn": 1}],
            actor={"user": "admin", "role": "owner", "tg_id": 1},
            admins=[{"user": "admin", "role": "owner", "tg_id": 1}],
            logs=[])
        self.assertIn(b"/badge?id=owner", page)
        self.assertIn(b"owner.png", page)
        self.assertNotIn(b"/admin/gifts", page)


if __name__ == "__main__":
    unittest.main()
